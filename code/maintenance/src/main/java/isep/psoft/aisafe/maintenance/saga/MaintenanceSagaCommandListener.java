package isep.psoft.aisafe.maintenance.saga;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import isep.sidis.common.messaging.EventMessageConverters;
import isep.sidis.common.messaging.MessagingNames;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.Date;

@Component
@ConditionalOnProperty(prefix = "aisafe.messaging", name = "enabled", havingValue = "true")
public class MaintenanceSagaCommandListener {

    private static final Logger log = LoggerFactory.getLogger(MaintenanceSagaCommandListener.class);
    private static final JsonMapper JSON = EventMessageConverters.jsonMapper();

    private final MaintenanceWindowCommandHandler handler;
    private final RabbitTemplate rabbit;
    private final String defaultReplyTo;
    private final Duration confirmTimeout;
    private final MeterRegistry meters;

    public MaintenanceSagaCommandListener(MaintenanceWindowCommandHandler handler, RabbitTemplate rabbit,
                                          MeterRegistry meters,
                                          @Value("${maintenance.saga.default-reply-to:flightoperations.saga-replies}")
                                          String defaultReplyTo,
                                          @Value("${aisafe.messaging.confirm-timeout:5s}") Duration confirmTimeout) {
        this.handler = handler;
        this.rabbit = rabbit;
        this.defaultReplyTo = defaultReplyTo;
        this.confirmTimeout = confirmTimeout;
        this.meters = meters;
    }

    @RabbitListener(id = "maintenance-saga-commands", queues = SagaMessages.COMMANDS_QUEUE, autoStartup = "false")
    public void on(Message message) {
        VerifyMaintenanceWindowCommand command = parse(message);
        MessageProperties in = message.getMessageProperties();
        String traceparent = in.getHeader(SagaMessages.TRACEPARENT_HEADER);
        boolean ownTraceId = MDC.get("traceId") == null;
        MDC.put("sagaId", command.sagaId() == null ? "-" : command.sagaId());
        if (ownTraceId) {
            MDC.put("traceId", traceId(traceparent));
        }
        Timer.Sample sample = Timer.start(meters);
        try {
            MaintenanceWindowCommandHandler.Handled handled;
            try {
                handled = handler.handle(command);
            } catch (InvalidSagaCommandException e) {
                throw new AmqpRejectAndDontRequeueException(e.getMessage() + " Sent to the dead-letter queue.", e);
            }
            String replyTo = replyTo(in, command);
            send(replyTo, handled.reply(), in, traceparent);
            String outcome = handled.reply().outcome();
            String reason = handled.reply().reason() == null ? "none" : handled.reply().reason();
            String duplicate = String.valueOf(handled.duplicate());
            sample.stop(meters.timer("aisafe.saga.step", "step", "T3a", "outcome", outcome, "duplicate", duplicate));
            meters.counter("aisafe.saga.commands", "step", "T3a", "outcome", outcome, "reason", reason,
                    "duplicate", duplicate).increment();
            log.info("Saga {} step {}: {} for {} [{} - {}] -> {} {} sent to {}{}", command.sagaId(), command.step(),
                    command.commandType(), command.aircraftRegistration(), command.windowStart(),
                    command.windowEnd(), handled.reply().replyType(),
                    handled.reply().reason() == null ? "" : "(" + handled.reply().reason() + ")", replyTo,
                    handled.duplicate() ? " (duplicate: stored reply)" : "");
        } finally {
            MDC.remove("sagaId");
            if (ownTraceId) {
                MDC.remove("traceId");
            }
        }
    }

    private VerifyMaintenanceWindowCommand parse(Message message) {
        try {
            return JSON.readValue(message.getBody(), VerifyMaintenanceWindowCommand.class);
        } catch (JacksonException e) {
            throw new AmqpRejectAndDontRequeueException("Malformed saga command: sent to the dead-letter queue", e);
        }
    }

    private String replyTo(MessageProperties in, VerifyMaintenanceWindowCommand command) {
        if (in.getReplyTo() != null && !in.getReplyTo().isBlank()) {
            return in.getReplyTo();
        }
        if (command.replyTo() != null && !command.replyTo().isBlank()) {
            return command.replyTo();
        }
        return defaultReplyTo;
    }

    private void send(String replyTo, MaintenanceWindowReply reply, MessageProperties in, String traceparent) {
        MessageProperties props = new MessageProperties();
        props.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        props.setContentEncoding("UTF-8");
        props.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
        props.setType(reply.replyType());
        props.setMessageId(reply.commandId() + ":reply");
        props.setCorrelationId(in.getCorrelationId() != null ? in.getCorrelationId() : reply.commandId());
        props.setAppId("maintenance");
        props.setTimestamp(Date.from(reply.respondedAt()));
        props.setHeader(SagaMessages.SAGA_ID_HEADER, reply.sagaId());
        props.setHeader(SagaMessages.SAGA_STEP_HEADER, reply.step());
        Object correlation = in.getHeader(MessagingNames.CORRELATION_ID_HEADER);
        if (correlation != null) {
            props.setHeader(MessagingNames.CORRELATION_ID_HEADER, correlation);
        }
        if (traceparent != null && props.getHeader(SagaMessages.TRACEPARENT_HEADER) == null) {
            props.setHeader(SagaMessages.TRACEPARENT_HEADER, traceparent);
        }
        Message out = new Message(JSON.writeValueAsBytes(reply), props);
        if (rabbit.getConnectionFactory().isSimplePublisherConfirms()) {
            rabbit.invoke(ops -> {
                ops.send("", replyTo, out);
                ops.waitForConfirmsOrDie(confirmTimeout.toMillis());
                return null;
            });
        } else {
            rabbit.send("", replyTo, out);
        }
    }

    static String traceId(String traceparent) {
        if (traceparent == null) {
            return "-";
        }
        String[] parts = traceparent.split("-");
        return parts.length >= 2 && parts[1].length() == 32 ? parts[1] : "-";
    }
}
