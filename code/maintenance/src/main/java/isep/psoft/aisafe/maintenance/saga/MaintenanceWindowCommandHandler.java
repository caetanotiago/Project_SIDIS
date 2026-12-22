package isep.psoft.aisafe.maintenance.saga;

import isep.psoft.aisafe.maintenance.dto.MaintenanceWindowDTO;
import isep.psoft.aisafe.maintenance.query.MaintenanceWindowService;
import isep.sidis.common.messaging.EventMessageConverters;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class MaintenanceWindowCommandHandler {

    private static final Logger log = LoggerFactory.getLogger(MaintenanceWindowCommandHandler.class);
    private static final JsonMapper JSON = EventMessageConverters.jsonMapper();

    private final MaintenanceWindowService windows;
    private final SagaCommandLogRepository commandLog;
    private final String instanceId;
    private final Clock clock;

    public record Handled(MaintenanceWindowReply reply, boolean duplicate) { }

    @Autowired
    public MaintenanceWindowCommandHandler(MaintenanceWindowService windows, SagaCommandLogRepository commandLog,
                                           @Value("${aisafe.instance-id}") String instanceId) {
        this(windows, commandLog, instanceId, Clock.systemUTC());
    }

    MaintenanceWindowCommandHandler(MaintenanceWindowService windows, SagaCommandLogRepository commandLog,
                                    String instanceId, Clock clock) {
        this.windows = windows;
        this.commandLog = commandLog;
        this.instanceId = instanceId;
        this.clock = clock;
    }

    @Transactional
    public Handled handle(VerifyMaintenanceWindowCommand command) {
        if (command == null || command.commandId() == null || command.commandId().isBlank()) {
            throw new InvalidSagaCommandException("A saga command needs a commandId (idempotency key).");
        }
        if (command.commandType() != null && !SagaMessages.VERIFY_WINDOW.equals(command.commandType())) {
            throw new InvalidSagaCommandException("Unknown saga command type " + command.commandType() + ".");
        }
        Instant now = clock.instant();
        Optional<SagaCommandLog> seen = commandLog.findById(command.commandId());
        if (seen.isPresent()) {
            SagaCommandLog entry = seen.get();
            entry.receivedAgain(now);
            log.info("Duplicate saga command {} (saga {}, delivery {}): not processed again, stored reply {} reused",
                    command.commandId(), entry.getSagaId(), entry.getDeliveries(), entry.getOutcome());
            return new Handled(JSON.readValue(entry.getReplyJson(), MaintenanceWindowReply.class), true);
        }
        MaintenanceWindowReply reply = decide(command, now);
        commandLog.save(new SagaCommandLog(command, reply, JSON.writeValueAsString(reply), instanceId, now));
        return new Handled(reply, false);
    }

    private MaintenanceWindowReply decide(VerifyMaintenanceWindowCommand command, Instant now) {
        if (command.sagaId() == null || command.sagaId().isBlank()) {
            return failure(command, SagaMessages.INVALID_COMMAND, "The command has no sagaId.", now);
        }
        try {
            MaintenanceWindowDTO window = windows.verifyFromLocalCopies(command.aircraftRegistration(), command.windowStart(),
                    command.windowEnd());
            return new MaintenanceWindowReply(command.commandId(),
                    window.available() ? SagaMessages.WINDOW_VERIFIED : SagaMessages.WINDOW_REJECTED,
                    SagaMessages.SCHEMA_VERSION, command.sagaId(), command.step(),
                    window.available() ? SagaMessages.SUCCESS : SagaMessages.FAILURE,
                    window.aircraftRegistration(), command.windowStart(), command.windowEnd(), window.reason(),
                    window.findings(), instanceId, now);
        } catch (IllegalArgumentException e) {
            return failure(command, SagaMessages.INVALID_COMMAND, e.getMessage(), now);
        } catch (EntityNotFoundException e) {
            return failure(command, SagaMessages.UNKNOWN_AIRCRAFT, e.getMessage(), now);
        }
    }

    private MaintenanceWindowReply failure(VerifyMaintenanceWindowCommand command, String reason, String detail,
                                           Instant now) {
        return new MaintenanceWindowReply(command.commandId(), SagaMessages.WINDOW_REJECTED,
                SagaMessages.SCHEMA_VERSION, command.sagaId(), command.step(), SagaMessages.FAILURE,
                command.aircraftRegistration(), command.windowStart(), command.windowEnd(), reason,
                List.of(new MaintenanceWindowDTO.Finding(reason, command.aircraftRegistration(), detail)),
                instanceId, now);
    }
}
