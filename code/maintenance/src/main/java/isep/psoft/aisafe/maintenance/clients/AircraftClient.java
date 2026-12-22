package isep.psoft.aisafe.maintenance.clients;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import isep.sidis.common.http.AisafeHeaders;
import isep.sidis.common.remote.RemoteServiceUnavailableException;
import isep.sidis.common.remote.ReplicatedServiceClient;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@Component
public class AircraftClient {

    private static final int PAGE_SIZE = 100;
    private static final ParameterizedTypeReference<RemotePage<AircraftSnapshot>> AIRCRAFT_PAGE =
            new ParameterizedTypeReference<>() { };
    private static final ParameterizedTypeReference<RemotePage<OperationalHours>> HOURS_PAGE =
            new ParameterizedTypeReference<>() { };

    public static final String RESILIENCE_NAME = "aircraftManagement";

    private final ReplicatedServiceClient aircraftService;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;
    private final Bulkhead bulkhead;

    @Autowired
    public AircraftClient(@Qualifier("aircraftService") ReplicatedServiceClient aircraftService,
                          CircuitBreakerRegistry circuitBreakers, RetryRegistry retries, BulkheadRegistry bulkheads) {
        this(aircraftService, circuitBreakers.circuitBreaker(RESILIENCE_NAME), retries.retry(RESILIENCE_NAME),
                bulkheads.bulkhead(RESILIENCE_NAME));
    }

    AircraftClient(ReplicatedServiceClient aircraftService, CircuitBreaker circuitBreaker, Retry retry,
                   Bulkhead bulkhead) {
        this.aircraftService = aircraftService;
        this.circuitBreaker = circuitBreaker;
        this.retry = retry;
        this.bulkhead = bulkhead;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record RemotePage<T>(List<T> content, int totalPages) { }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record OperationalHours(String registrationNumber, Double totalHours) { }

    record StatusUpdate(String status) { }

    public record Fleet(List<AircraftSnapshot> aircraft, boolean partial) { }

    public record FlightHours(Map<String, Double> hoursByRegistration, boolean partial) {
        public double of(String registration) {
            return hoursByRegistration.getOrDefault(registration.toUpperCase(), 0.0);
        }
    }

    public AircraftSnapshot getAircraft(String registrationNumber) {
        return translate(() -> aircraftService.call((rest, baseUrl) -> rest.get()
                        .uri(baseUrl + "/api/aircrafts/{reg}", registrationNumber)
                        .retrieve()
                        .body(AircraftSnapshot.class)),
                "Aircraft not found: " + registrationNumber);
    }

    public AircraftSnapshot updateStatus(String registrationNumber, String status) {
        return translate(() -> aircraftService.call((rest, baseUrl) -> rest.patch()
                        .uri(baseUrl + "/api/aircrafts/{reg}/status", registrationNumber)
                        .body(new StatusUpdate(status))
                        .retrieve()
                        .body(AircraftSnapshot.class)),
                "Aircraft not found: " + registrationNumber);
    }

    public boolean modelExists(String modelName) {
        try {
            translate(() -> aircraftService.call((rest, baseUrl) -> rest.get()
                            .uri(baseUrl + "/api/aircraft-models/{model}", modelName)
                            .retrieve()
                            .toBodilessEntity()),
                    "Aircraft model not found: " + modelName);
            return true;
        } catch (EntityNotFoundException e) {
            return false;
        }
    }

    public Fleet fleet() {
        List<AircraftSnapshot> all = new ArrayList<>();
        boolean partial = false;
        int page = 0;
        int totalPages;
        do {
            ResponseEntity<RemotePage<AircraftSnapshot>> response = getPage("/api/aircrafts", page, AIRCRAFT_PAGE);
            partial |= isPartial(response);
            RemotePage<AircraftSnapshot> body = response.getBody();
            if (body == null || body.content() == null) {
                break;
            }
            all.addAll(body.content());
            totalPages = body.totalPages();
            page++;
        } while (page < totalPages);
        return new Fleet(all, partial);
    }

    public FlightHours flightHours() {
        Map<String, Double> hours = new HashMap<>();
        boolean partial = false;
        int page = 0;
        int totalPages;
        do {
            ResponseEntity<RemotePage<OperationalHours>> response =
                    getPage("/api/aircrafts/operational-hours", page, HOURS_PAGE);
            partial |= isPartial(response);
            RemotePage<OperationalHours> body = response.getBody();
            if (body == null || body.content() == null) {
                break;
            }
            body.content().forEach(h -> hours.put(h.registrationNumber().toUpperCase(),
                    h.totalHours() == null ? 0.0 : h.totalHours()));
            totalPages = body.totalPages();
            page++;
        } while (page < totalPages);
        return new FlightHours(hours, partial);
    }

    private <T> ResponseEntity<RemotePage<T>> getPage(String path, int page,
                                                      ParameterizedTypeReference<RemotePage<T>> type) {
        return translate(() -> aircraftService.call((rest, baseUrl) -> rest.get()
                        .uri(baseUrl + path + "?page={page}&size={size}", page, PAGE_SIZE)
                        .retrieve()
                        .toEntity(type)),
                "Not found: " + path);
    }

    private <T> T translate(Supplier<T> call, String notFoundMessage) {
        Supplier<T> guarded = Bulkhead.decorateSupplier(bulkhead, () -> translated(call, notFoundMessage));
        guarded = CircuitBreaker.decorateSupplier(circuitBreaker, guarded);
        guarded = Retry.decorateSupplier(retry, guarded);
        try {
            return guarded.get();
        } catch (CallNotPermittedException | BulkheadFullException e) {
            throw new RemoteServiceUnavailableException("Aircraft Management", e);
        }
    }

    private static <T> T translated(Supplier<T> call, String notFoundMessage) {
        try {
            return call.get();
        } catch (HttpClientErrorException.NotFound e) {
            throw new EntityNotFoundException(notFoundMessage);
        } catch (HttpClientErrorException e) {
            HttpStatus status = HttpStatus.valueOf(e.getStatusCode().value());
            throw new ResponseStatusException(status, "Aircraft Management: " + errorMessage(e), e);
        }
    }

    private static boolean isPartial(ResponseEntity<?> response) {
        return "true".equalsIgnoreCase(response.getHeaders().getFirst(AisafeHeaders.PARTIAL_RESPONSE));
    }

    private static String errorMessage(HttpClientErrorException e) {
        try {
            Map<?, ?> body = e.getResponseBodyAs(Map.class);
            if (body != null && body.get("error") != null) {
                return String.valueOf(body.get("error"));
            }
        } catch (RuntimeException ignored) {

        }
        return e.getStatusText().isBlank() ? "request rejected (" + e.getStatusCode().value() + ")" : e.getStatusText();
    }
}
