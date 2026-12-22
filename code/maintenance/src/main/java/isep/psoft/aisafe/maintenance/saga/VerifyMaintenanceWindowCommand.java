package isep.psoft.aisafe.maintenance.saga;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VerifyMaintenanceWindowCommand(String commandId, String commandType, Integer schemaVersion,
                                             String sagaId, String sagaType, String step,
                                             String aircraftRegistration, Instant windowStart, Instant windowEnd,
                                             String replyTo, Instant issuedAt) {
}
