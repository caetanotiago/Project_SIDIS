package isep.psoft.aisafe.maintenance.clients;

import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import isep.sidis.common.remote.RemoteServiceUnavailableException;
import isep.sidis.common.remote.ReplicatedServiceClient;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AircraftClientResilienceTest {

    private final ReplicatedServiceClient remote = mock(ReplicatedServiceClient.class);
    private final AircraftManagementFailurePredicate failure = new AircraftManagementFailurePredicate();
    private final CircuitBreaker breaker = CircuitBreaker.of("it", CircuitBreakerConfig.custom()
            .slidingWindowSize(4).minimumNumberOfCalls(4).failureRateThreshold(50)
            .waitDurationInOpenState(Duration.ofMinutes(1)).recordException(failure).build());
    private final Retry retry = Retry.of("it", RetryConfig.custom().maxAttempts(3).waitDuration(Duration.ofMillis(1))
            .retryOnException(failure).build());
    private final AircraftClient client = new AircraftClient(remote, breaker, retry, Bulkhead.ofDefaults("it"));

    @Test
    void anUnavailableServiceIsRetriedAndThenOpensTheCircuit() {
        when(remote.call(any())).thenThrow(new RemoteServiceUnavailableException("Aircraft Management", null));

        assertThrows(RemoteServiceUnavailableException.class, () -> client.getAircraft("CS-TUA"));
        verify(remote, times(3)).call(any());
        assertThrows(RemoteServiceUnavailableException.class, () -> client.getAircraft("CS-TUA"));

        assertEquals(CircuitBreaker.State.OPEN, breaker.getState());
        RemoteServiceUnavailableException open =
                assertThrows(RemoteServiceUnavailableException.class, () -> client.getAircraft("CS-TUA"));
        assertTrue(open.getCause() instanceof CallNotPermittedException);
        verify(remote, times(4)).call(any());
    }

    @Test
    void businessAnswersAreNeitherRetriedNorCountedAsFailures() {
        when(remote.call(any())).thenThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND, "nf", null, null, null));

        for (int i = 0; i < 6; i++) {
            assertThrows(EntityNotFoundException.class, () -> client.getAircraft("CS-XXX"));
        }

        verify(remote, times(6)).call(any());
        assertEquals(CircuitBreaker.State.CLOSED, breaker.getState());
        assertEquals(0, breaker.getMetrics().getNumberOfFailedCalls());
    }
}
