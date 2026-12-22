package isep.psoft.aisafe.maintenance.query;

import isep.psoft.aisafe.maintenance.clients.AircraftClient.FlightHours;
import isep.psoft.aisafe.maintenance.clients.AircraftSnapshot;
import isep.psoft.aisafe.maintenance.domain.MaintenanceDuePolicy;
import isep.psoft.aisafe.maintenance.domain.MaintenanceStatus;
import isep.psoft.aisafe.maintenance.domain.alerts.DueContext;
import isep.psoft.aisafe.maintenance.dto.LastCompletionDTO;
import isep.psoft.aisafe.maintenance.dto.MaintenanceWindowDTO;
import isep.psoft.aisafe.maintenance.dto.MaintenanceWindowDTO.Finding;
import isep.psoft.aisafe.maintenance.query.external.FleetDirectory;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MaintenanceWindowService {

    private final FleetDirectory fleetDirectory;
    private final ReplicatedMaintenanceRecordRepository records;
    private final ViewMaintenanceTemplatesService templates;
    private final MaintenanceStatisticsService statistics;
    private final MaintenanceDuePolicy policy = MaintenanceDuePolicy.standard();

    @Transactional(noRollbackFor = {IllegalArgumentException.class, EntityNotFoundException.class})
    public MaintenanceWindowDTO verify(String registration, Instant windowStart, Instant windowEnd) {
        return verify(registration, windowStart, windowEnd, true);
    }

    @Transactional(readOnly = true, noRollbackFor = {IllegalArgumentException.class, EntityNotFoundException.class})
    public MaintenanceWindowDTO verifyFromLocalCopies(String registration, Instant windowStart, Instant windowEnd) {
        return verify(registration, windowStart, windowEnd, false);
    }

    private MaintenanceWindowDTO verify(String registration, Instant windowStart, Instant windowEnd,
                                        boolean askAircraftManagement) {
        if (registration == null || registration.isBlank()) {
            throw new IllegalArgumentException("The aircraft registration is required.");
        }
        if (windowStart == null || windowEnd == null) {
            throw new IllegalArgumentException("The start and the end of the window are required.");
        }
        if (!windowEnd.isAfter(windowStart)) {
            throw new IllegalArgumentException("The end of the window must be after its start.");
        }
        AircraftSnapshot aircraft = askAircraftManagement ? fleetDirectory.aircraft(registration.trim())
                : fleetDirectory.knownAircraft(registration.trim()).orElseThrow(() -> new EntityNotFoundException(
                        "Aircraft " + registration.trim() + " is not in the local copy of the fleet."));
        String reg = aircraft.registrationNumber();

        List<Finding> findings = new ArrayList<>();
        records.findByAircraftRegistrationIgnoreCaseAndStatus(reg, MaintenanceStatus.IN_PROGRESS.name())
                .forEach(r -> findings.add(Finding.ongoing(r)));

        FlightHours hours = askAircraftManagement ? fleetDirectory.flightHours() : fleetDirectory.localFlightHours();
        double hoursAtEnd = hours.of(reg)
                + Duration.between(windowStart, windowEnd).toMinutes() / 60.0;
        LocalDate lastDay = windowEnd.atZone(ZoneOffset.UTC).toLocalDate();
        Map<String, LastCompletionDTO> last = statistics.lastCompletions();
        for (ReplicatedMaintenanceTemplate template : templates.periodic()) {
            if (!template.appliesTo(aircraft.modelName())) {
                continue;
            }
            LastCompletionDTO previous = last.get(LastCompletionDTO.key(reg, template.getTemplateId()));
            if (previous != null && previous.ongoing()) {
                continue;
            }
            DueContext context = new DueContext(reg, aircraft.modelName(), aircraft.manufacturingDate(),
                    template.getTemplateId(), template.getName(), template.getFlightHoursInterval(),
                    template.getCalendarDaysInterval(),
                    previous == null ? null : previous.lastCompletionDate(),
                    previous == null ? null : previous.aircraftFlightHours(),
                    hoursAtEnd, lastDay);
            policy.evaluate(context).forEach(alert -> findings.add(Finding.due(alert)));
        }
        return MaintenanceWindowDTO.of(reg, windowStart, windowEnd, findings);
    }
}
