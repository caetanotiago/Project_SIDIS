package isep.psoft.aisafe.maintenance.saga;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "SAGA_COMMAND_LOG")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SagaCommandLog {

    @Id
    private String commandId;

    private String sagaId;
    private String step;
    private String commandType;
    private String outcome;
    private String reason;

    @Column(length = 8000)
    private String replyJson;

    private String handledBy;
    private Instant firstReceivedAt;
    private Instant lastReceivedAt;
    private int deliveries;

    SagaCommandLog(VerifyMaintenanceWindowCommand command, MaintenanceWindowReply reply, String replyJson,
                   String handledBy, Instant receivedAt) {
        this.commandId = command.commandId();
        this.sagaId = command.sagaId();
        this.step = command.step();
        this.commandType = command.commandType();
        this.outcome = reply.outcome();
        this.reason = reply.reason();
        this.replyJson = replyJson;
        this.handledBy = handledBy;
        this.firstReceivedAt = receivedAt;
        this.lastReceivedAt = receivedAt;
        this.deliveries = 1;
    }

    void receivedAgain(Instant at) {
        this.deliveries++;
        this.lastReceivedAt = at;
    }
}
