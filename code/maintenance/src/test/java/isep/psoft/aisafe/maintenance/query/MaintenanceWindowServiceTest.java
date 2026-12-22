package isep.psoft.aisafe.maintenance.query;

import isep.psoft.aisafe.maintenance.clients.AircraftClient.FlightHours;
import isep.psoft.aisafe.maintenance.clients.AircraftSnapshot;
import isep.psoft.aisafe.maintenance.dto.LastCompletionDTO;
import isep.psoft.aisafe.maintenance.dto.MaintenanceWindowDTO;
import isep.psoft.aisafe.maintenance.query.external.FleetDirectory;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MaintenanceWindowServiceTest {

    @Mock FleetDirectory fleetDirectory;
    @Mock ReplicatedMaintenanceRecordRepository records;
    @Mock ViewMaintenanceTemplatesService templates;
    @Mock MaintenanceStatisticsService statistics;
    @InjectMocks MaintenanceWindowService service;

    private final LocalDate today = LocalDate.now(ZoneOffset.UTC);

    @BeforeEach
    void aircraftBuiltOneHundredDaysAgo() {
        when(fleetDirectory.aircraft("CS-TUA"))
                .thenReturn(new AircraftSnapshot("CS-TUA", "A320", today.minusDays(100), "AVAILABLE"));
        when(templates.periodic()).thenReturn(List.of(ReadModelFixtures.template("a-check", "A-Check", 500, 120, "A320")));
        when(statistics.lastCompletions()).thenReturn(Map.of());
        when(records.findByAircraftRegistrationIgnoreCaseAndStatus("CS-TUA", "IN_PROGRESS")).thenReturn(List.of());
        when(fleetDirectory.flightHours()).thenReturn(new FlightHours(Map.of("CS-TUA", 100.0), false));
    }

    private static Instant inDays(long days) {
        return Instant.now().plus(Duration.ofDays(days));
    }

    @Test
    void aWindowWithoutOngoingOrDueMaintenanceIsAvailable() {
        MaintenanceWindowDTO window = service.verify("CS-TUA", inDays(1), inDays(1).plus(Duration.ofHours(3)));

        assertTrue(window.available());
        assertNull(window.reason());
        assertTrue(window.findings().isEmpty());
    }

    @Test
    void anOngoingRecordBlocksTheWindow() {
        when(records.findByAircraftRegistrationIgnoreCaseAndStatus("CS-TUA", "IN_PROGRESS"))
                .thenReturn(List.of(ReadModelFixtures.ongoing("r-1", "CS-TUA", "A320", "a-check", 120)));

        MaintenanceWindowDTO window = service.verify("CS-TUA", inDays(1), inDays(1).plus(Duration.ofHours(3)));

        assertFalse(window.available());
        assertEquals(MaintenanceWindowDTO.ONGOING_MAINTENANCE, window.reason());
        assertEquals("r-1", window.findings().get(0).reference());
    }

    @Test
    void maintenanceThatBecomesDueBeforeTheEndOfTheWindowBlocksIt() {
        MaintenanceWindowDTO before = service.verify("CS-TUA", inDays(18), inDays(18).plus(Duration.ofHours(2)));
        MaintenanceWindowDTO after = service.verify("CS-TUA", inDays(21), inDays(21).plus(Duration.ofHours(2)));

        assertTrue(before.available(), before.toString());
        assertFalse(after.available());
        assertEquals(MaintenanceWindowDTO.MAINTENANCE_DUE, after.reason());
        assertEquals("DUE_CALENDAR_DAYS", after.findings().get(0).type());
    }

    @Test
    void theFlightItselfCountsForTheFlightHoursInterval() {
        when(fleetDirectory.flightHours()).thenReturn(new FlightHours(Map.of("CS-TUA", 497.0), false));

        MaintenanceWindowDTO shortFlight = service.verify("CS-TUA", inDays(1), inDays(1).plus(Duration.ofHours(2)));
        MaintenanceWindowDTO longFlight = service.verify("CS-TUA", inDays(1), inDays(1).plus(Duration.ofHours(4)));

        assertTrue(shortFlight.available());
        assertEquals("DUE_FLIGHT_HOURS", longFlight.findings().get(0).type());
    }

    @Test
    void aTemplateAlreadyInProgressIsNotReportedTwice() {
        LastCompletionDTO ongoing = new LastCompletionDTO("CS-TUA", "a-check", null, null, true);
        when(statistics.lastCompletions()).thenReturn(Map.of(ongoing.key(), ongoing));

        MaintenanceWindowDTO window = service.verify("CS-TUA", inDays(30), inDays(30).plus(Duration.ofHours(2)));

        assertTrue(window.available());
    }

    @Test
    void theSagaStepUsesOnlyTheLocalCopiesAndNeverCallsAircraftManagement() {
        when(fleetDirectory.knownAircraft("CS-TUA"))
                .thenReturn(Optional.of(new AircraftSnapshot("CS-TUA", "A320", today.minusDays(100), "AVAILABLE")));
        when(fleetDirectory.localFlightHours()).thenReturn(new FlightHours(Map.of("CS-TUA", 100.0), false));

        assertTrue(service.verifyFromLocalCopies("CS-TUA", inDays(1), inDays(1).plus(Duration.ofHours(2))).available());
        assertThrows(EntityNotFoundException.class,
                () -> service.verifyFromLocalCopies("CS-XXX", inDays(1), inDays(1).plus(Duration.ofHours(2))));
        verify(fleetDirectory, never()).aircraft(any());
        verify(fleetDirectory, never()).flightHours();
    }

    @Test
    void anInvalidWindowIsRejectedBeforeAnyLookup() {
        assertThrows(IllegalArgumentException.class,
                () -> service.verify("CS-TUA", inDays(2), inDays(1)));
        assertThrows(IllegalArgumentException.class, () -> service.verify(" ", inDays(1), inDays(2)));
        verify(fleetDirectory, never()).aircraft(any());
    }
}
