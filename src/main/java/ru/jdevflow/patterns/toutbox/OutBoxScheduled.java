package ru.jdevflow.patterns.toutbox;

import ru.jdevflow.patterns.toutbox.dto.OutBoxMessage;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Сохраняем исходящее событие в одной транзакции с бизнес-логикой.
 * Запланируем отправку после коммита.
 */
@Component
public interface OutBoxScheduled {

    @EventListener
    @Transactional
    void execute(OutBoxMessage<?> event);

}
