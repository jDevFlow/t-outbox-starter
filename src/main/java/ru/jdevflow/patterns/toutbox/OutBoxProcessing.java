package ru.jdevflow.patterns.toutbox;

import ru.jdevflow.patterns.toutbox.dto.OutBoxMessage;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Процесс отправки исходящего сообщения во внешнюю систему.
 */
@Component
public interface OutBoxProcessing {

    @TransactionalEventListener
    void execute(OutBoxMessage<?> event);

}
