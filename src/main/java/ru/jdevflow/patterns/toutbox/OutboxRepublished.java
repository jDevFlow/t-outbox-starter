package ru.jdevflow.patterns.toutbox;

import ru.jdevflow.patterns.toutbox.dto.OutBoxMessage;

import org.springframework.transaction.annotation.Transactional;

public interface OutboxRepublished {

    @Transactional
    void republish(OutBoxMessage<?> message);
}
