package isep.psoft.aisafe.maintenance.saga;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import isep.psoft.aisafe.maintenance.dto.MaintenanceWindowDTO;

import java.time.Instant;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MaintenanceWindowReply(String commandId, String replyType, int schemaVersion, String sagaId,
                                     String step, String outcome, String aircraftRegistration,
                                     Instant windowStart, Instant windowEnd, String reason,
                                     List<MaintenanceWindowDTO.Finding> findings, String respondedBy,
                                     Instant respondedAt) {
}
