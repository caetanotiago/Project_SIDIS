package isep.psoft.aisafe.infrastructure.messaging;

import isep.psoft.aisafe.maintenance.saga.SagaMessages;
import isep.sidis.common.messaging.EventSubscription;
import isep.sidis.common.messaging.MessagingNames;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.QueueInformation;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@ConditionalOnProperty(prefix = "aisafe.messaging", name = "enabled", havingValue = "true")
public class DeadLetterService {

    public static final String REPROCESSED_HEADER = "x-aisafe-reprocessed";

    private static final Logger log = LoggerFactory.getLogger(DeadLetterService.class);

    private final RabbitTemplate rabbit;
    private final AmqpAdmin admin;
    private final List<String> queues;

    public record DeadLetterQueue(String queue, String deadLetterQueue, long messages) { }

    public record Reprocessed(String queue, int moved, List<String> reasons) { }

    public DeadLetterService(RabbitTemplate rabbit, AmqpAdmin admin, List<EventSubscription> subscriptions) {
        this.rabbit = rabbit;
        this.admin = admin;
        List<String> names = new ArrayList<>(subscriptions.stream().map(EventSubscription::getQueueName).toList());
        names.add(SagaMessages.COMMANDS_QUEUE);
        this.queues = List.copyOf(names);
    }

    public List<DeadLetterQueue> inspect() {
        return queues.stream().map(q -> {
            String dlq = MessagingNames.deadLetterQueue(q);
            QueueInformation info = admin.getQueueInfo(dlq);
            return new DeadLetterQueue(q, dlq, info == null ? 0 : info.getMessageCount());
        }).toList();
    }

    public Reprocessed reprocess(String queue, int max) {
        if (!queues.contains(queue)) {
            throw new IllegalArgumentException("Unknown queue " + queue + ". Queues of this replica: " + queues);
        }
        if (max < 1 || max > 1000) {
            throw new IllegalArgumentException("max must be between 1 and 1000.");
        }
        String dlq = MessagingNames.deadLetterQueue(queue);
        Map<String, Integer> reasons = new LinkedHashMap<>();
        int moved = 0;
        while (moved < max) {
            Message message = rabbit.receive(dlq);
            if (message == null) {
                break;
            }
            Object previous = message.getMessageProperties().getHeader(REPROCESSED_HEADER);
            int count = previous instanceof Number n ? n.intValue() + 1 : 1;
            message.getMessageProperties().setHeader(REPROCESSED_HEADER, count);
            reasons.merge(reason(message), 1, Integer::sum);
            rabbit.send("", queue, message);
            moved++;
        }
        log.info("Reprocessed {} message(s) from {} back to {}: {}", moved, dlq, queue, reasons);
        return new Reprocessed(queue, moved, reasons.entrySet().stream()
                .map(e -> e.getKey() + " x" + e.getValue()).toList());
    }

    @SuppressWarnings("unchecked")
    private static String reason(Message message) {
        Object death = message.getMessageProperties().getHeader("x-death");
        if (death instanceof List<?> list && !list.isEmpty() && list.get(0) instanceof Map<?, ?> first) {
            Object reason = ((Map<String, Object>) first).get("reason");
            return reason == null ? "unknown" : reason.toString();
        }
        return "unknown";
    }
}
