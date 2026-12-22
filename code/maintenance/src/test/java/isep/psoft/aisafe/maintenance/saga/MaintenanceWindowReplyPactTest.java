package isep.psoft.aisafe.maintenance.saga;

import au.com.dius.pact.provider.MessageAndMetadata;
import au.com.dius.pact.provider.PactVerifyProvider;
import au.com.dius.pact.provider.junit5.MessageTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactFolder;
import isep.psoft.aisafe.maintenance.dto.MaintenanceWindowDTO;
import isep.psoft.aisafe.maintenance.query.MaintenanceWindowService;
import isep.sidis.common.messaging.EventMessageConverters;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Provider("maintenance-saga-t3a")
@PactFolder("pacts")
class MaintenanceWindowReplyPactTest {

    static {
        System.setProperty("pact_do_not_track", "true");
    }

    private static final Instant START = Instant.parse("2026-12-30T10:00:00Z");
    private static final Instant END = START.plus(Duration.ofMinutes(150));

    private final MaintenanceWindowService windows = mock(MaintenanceWindowService.class);
    private final MaintenanceWindowCommandHandler handler = new MaintenanceWindowCommandHandler(windows,
            mock(SagaCommandLogRepository.class), "maintenance-1",
            Clock.fixed(Instant.parse("2026-12-29T18:00:01Z"), ZoneOffset.UTC));

    @BeforeEach
    void target(PactVerificationContext context) {
        context.setTarget(new MessageTestTarget());
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void theRepliesOfStepT3aHonourTheOrchestratorsContract(PactVerificationContext context) {
        context.verifyInteraction();
    }

    @State("the aircraft has no ongoing or due maintenance in the window")
    void free() {
        when(windows.verifyFromLocalCopies("CS-TUA", START, END))
                .thenReturn(MaintenanceWindowDTO.of("CS-TUA", START, END, List.of()));
    }

    @State("the aircraft has maintenance due before the end of the window")
    void due() {
        when(windows.verifyFromLocalCopies("CS-TUA", START, END)).thenReturn(MaintenanceWindowDTO.of("CS-TUA", START,
                END, List.of(new MaintenanceWindowDTO.Finding("DUE_CALENDAR_DAYS", "a-check", "due by calendar days"))));
    }

    @PactVerifyProvider("a MaintenanceWindowVerified reply to VerifyMaintenanceWindow")
    MessageAndMetadata verified() {
        return reply("sfo-0001");
    }

    @PactVerifyProvider("a MaintenanceWindowRejected reply to VerifyMaintenanceWindow")
    MessageAndMetadata rejected() {
        return reply("sfo-0002");
    }

    private MessageAndMetadata reply(String sagaId) {
        VerifyMaintenanceWindowCommand command = new VerifyMaintenanceWindowCommand(UUID.randomUUID().toString(),
                SagaMessages.VERIFY_WINDOW, 1, sagaId, "SFO", "T3a", "CS-TUA", START, END, null, START);
        MaintenanceWindowReply reply = handler.handle(command).reply();
        byte[] body = EventMessageConverters.jsonMapper().writeValueAsBytes(reply);
        return new MessageAndMetadata(body, Map.of("contentType", "application/json"));
    }
}
