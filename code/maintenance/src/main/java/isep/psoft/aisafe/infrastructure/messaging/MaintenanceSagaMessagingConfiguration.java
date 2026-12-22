package isep.psoft.aisafe.infrastructure.messaging;

import isep.psoft.aisafe.maintenance.saga.SagaMessages;
import isep.sidis.common.messaging.MessagingNames;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "aisafe.messaging", name = "enabled", havingValue = "true")
public class MaintenanceSagaMessagingConfiguration {

    @Bean
    public Declarables maintenanceSagaCommandsTopology() {
        DirectExchange commands = new DirectExchange(SagaMessages.COMMANDS_EXCHANGE, true, false);
        DirectExchange dlx = new DirectExchange(MessagingNames.DEAD_LETTER_EXCHANGE, true, false);
        Queue queue = QueueBuilder.durable(SagaMessages.COMMANDS_QUEUE)
                .singleActiveConsumer()
                .deadLetterExchange(MessagingNames.DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(SagaMessages.COMMANDS_QUEUE)
                .build();
        Queue dlq = QueueBuilder.durable(SagaMessages.COMMANDS_DLQ).build();
        return new Declarables(commands, dlx, queue, dlq,
                BindingBuilder.bind(queue).to(commands).with(SagaMessages.VERIFY_WINDOW_ROUTING_KEY),
                BindingBuilder.bind(dlq).to(dlx).with(SagaMessages.COMMANDS_QUEUE));
    }
}
