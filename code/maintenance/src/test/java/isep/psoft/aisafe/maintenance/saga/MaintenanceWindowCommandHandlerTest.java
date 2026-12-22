package isep.psoft.aisafe.maintenance.saga;

import isep.psoft.aisafe.maintenance.dto.MaintenanceWindowDTO;
import isep.psoft.aisafe.maintenance.query.MaintenanceWindowService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MaintenanceWindowCommandHandlerTest {

    private static final Instant NOW = Instant.parse("2026-12-29T09:00:00Z");
    private static final Instant START = Instant.parse("2026-12-30T10:00:00Z");
    private static final Instant END = START.plus(Duration.ofHours(2));

    private final MaintenanceWindowService windows = mock(MaintenanceWindowService.class);
    private final SagaCommandLogRepository log = mock(SagaCommandLogRepository.class);
    private final MaintenanceWindowCommandHandler handler =
            new MaintenanceWindowCommandHandler(windows, log, "maintenance-1", Clock.fixed(NOW, ZoneOffset.UTC));

    private static VerifyMaintenanceWindowCommand command(String commandId) {
        return new VerifyMaintenanceWindowCommand(commandId, SagaMessages.VERIFY_WINDOW, 1, "saga-1", "SFO", "T3a",
                "CS-TUA", START, END, null, NOW);
    }

    @Test
    void aNewCommandIsVerifiedLoggedAndAnsweredWithSuccess() {
        when(windows.verifyFromLocalCopies("CS-TUA", START, END)).thenReturn(MaintenanceWindowDTO.of("CS-TUA", START, END, List.of()));

        MaintenanceWindowCommandHandler.Handled handled = handler.handle(command("c-1"));

        assertFalse(handled.duplicate());
        assertEquals(SagaMessages.SUCCESS, handled.reply().outcome());
        assertEquals(SagaMessages.WINDOW_VERIFIED, handled.reply().replyType());
        assertEquals("saga-1", handled.reply().sagaId());
        assertEquals("maintenance-1", handled.reply().respondedBy());
        verify(log).save(any(SagaCommandLog.class));
    }

    @Test
    void aDuplicateCommandIsNotProcessedAgainAndGetsTheStoredReply() {
        when(windows.verifyFromLocalCopies("CS-TUA", START, END)).thenReturn(MaintenanceWindowDTO.of("CS-TUA", START, END,
                List.of(new MaintenanceWindowDTO.Finding("ONGOING_RECORD", "r-1", "in progress"))));
        MaintenanceWindowCommandHandler.Handled first = handler.handle(command("c-2"));
        ArgumentCaptor<SagaCommandLog> saved = ArgumentCaptor.forClass(SagaCommandLog.class);
        verify(log).save(saved.capture());
        when(log.findById("c-2")).thenReturn(Optional.of(saved.getValue()));

        MaintenanceWindowCommandHandler.Handled again = handler.handle(command("c-2"));

        assertTrue(again.duplicate());
        assertEquals(first.reply(), again.reply());
        assertEquals(2, saved.getValue().getDeliveries());
        verify(windows, times(1)).verifyFromLocalCopies(any(), any(), any());
        verify(log, times(1)).save(any());
    }

    @Test
    void anUnknownAircraftOrAnInvalidWindowIsABusinessFailureReply() {
        when(windows.verifyFromLocalCopies("CS-TUA", START, END)).thenThrow(new EntityNotFoundException("Aircraft not found: CS-TUA"));
        assertEquals(SagaMessages.UNKNOWN_AIRCRAFT, handler.handle(command("c-3")).reply().reason());

        doThrow(new IllegalArgumentException("bad window")).when(windows).verifyFromLocalCopies("CS-TUA", START, END);
        MaintenanceWindowReply invalid = handler.handle(command("c-4")).reply();
        assertEquals(SagaMessages.FAILURE, invalid.outcome());
        assertEquals(SagaMessages.INVALID_COMMAND, invalid.reason());
    }

    @Test
    void aCommandWithoutIdOrOfAnotherTypeIsRejected() {
        assertThrows(InvalidSagaCommandException.class, () -> handler.handle(command(" ")));
        VerifyMaintenanceWindowCommand other = new VerifyMaintenanceWindowCommand(UUID.randomUUID().toString(),
                "ReserveAircraft", 1, "saga-1", "SFO", "T3b", "CS-TUA", START, END, null, NOW);
        assertThrows(InvalidSagaCommandException.class, () -> handler.handle(other));
    }

    @Test
    void traceIdIsTakenFromTheW3cTraceparentHeader() {
        assertEquals("4bf92f3577b34da6a3ce929d0e0e4736",
                MaintenanceSagaCommandListener.traceId("00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01"));
        assertEquals("-", MaintenanceSagaCommandListener.traceId(null));
    }
}
