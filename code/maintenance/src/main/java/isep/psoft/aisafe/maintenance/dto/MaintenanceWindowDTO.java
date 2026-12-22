package isep.psoft.aisafe.maintenance.dto;

import isep.psoft.aisafe.maintenance.domain.alerts.MaintenanceAlert;
import isep.psoft.aisafe.maintenance.query.ReplicatedMaintenanceRecord;

import java.time.Instant;
import java.util.List;

public record MaintenanceWindowDTO(String aircraftRegistration, Instant windowStart, Instant windowEnd,
                                   boolean available, String reason, List<Finding> findings) {

    public static final String ONGOING_MAINTENANCE = "ONGOING_MAINTENANCE";
    public static final String MAINTENANCE_DUE = "MAINTENANCE_DUE";

    public record Finding(String type, String reference, String description) {

        public static final String ONGOING_RECORD = "ONGOING_RECORD";

        public static Finding ongoing(ReplicatedMaintenanceRecord record) {
            return new Finding(ONGOING_RECORD, record.getRecordId(),
                    "Maintenance record " + record.getRecordId() + " ('" + record.getTemplateName()
                            + "') started on " + record.getStartDate() + " is still in progress.");
        }

        public static Finding due(MaintenanceAlert alert) {
            return new Finding("DUE_" + alert.trigger().name(), alert.templateId(), alert.message());
        }
    }

    public static MaintenanceWindowDTO of(String registration, Instant windowStart, Instant windowEnd,
                                          List<Finding> findings) {
        String reason = null;
        if (findings.stream().anyMatch(f -> Finding.ONGOING_RECORD.equals(f.type()))) {
            reason = ONGOING_MAINTENANCE;
        } else if (!findings.isEmpty()) {
            reason = MAINTENANCE_DUE;
        }
        return new MaintenanceWindowDTO(registration, windowStart, windowEnd, findings.isEmpty(), reason,
                List.copyOf(findings));
    }
}
