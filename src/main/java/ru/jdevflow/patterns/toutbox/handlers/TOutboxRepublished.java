package ru.jdevflow.patterns.toutbox.handlers;

import ru.jdevflow.patterns.toutbox.OutboxRepublished;
import ru.jdevflow.patterns.toutbox.dto.DeliveryStatus;
import ru.jdevflow.patterns.toutbox.dto.OutBoxMessage;

import org.springframework.context.ApplicationEventPublisher;

public class TOutboxRepublished implements OutboxRepublished {

    private final ApplicationEventPublisher publisher;

    public TOutboxRepublished(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void republish(OutBoxMessage<?> message) {
        message.setStatus(DeliveryStatus.RESTORE);
        publisher.publishEvent(message);
    }
}
