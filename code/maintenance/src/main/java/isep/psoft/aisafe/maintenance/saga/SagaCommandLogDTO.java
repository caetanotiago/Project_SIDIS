package isep.psoft.aisafe.maintenance.saga;

import java.time.Instant;

public record SagaCommandLogDTO(String commandId, String sagaId, String step, String commandType, String outcome,
                                String reason, String handledBy, int deliveries, Instant firstReceivedAt,
                                Instant lastReceivedAt) {

    public static SagaCommandLogDTO from(SagaCommandLog e) {
        return new SagaCommandLogDTO(e.getCommandId(), e.getSagaId(), e.getStep(), e.getCommandType(),
                e.getOutcome(), e.getReason(), e.getHandledBy(), e.getDeliveries(), e.getFirstReceivedAt(),
                e.getLastReceivedAt());
    }
}
