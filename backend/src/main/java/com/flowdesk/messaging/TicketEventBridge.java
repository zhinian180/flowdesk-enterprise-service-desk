package com.flowdesk.messaging;

import com.flowdesk.config.RabbitConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class TicketEventBridge {
    private final RabbitTemplate rabbitTemplate;
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void afterCommit(TicketEvent event) {
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, event.eventType(), event);
    }
}
