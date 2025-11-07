package ru.jdevflow.patterns.toutbox;

import ru.jdevflow.patterns.toutbox.dto.OutBoxMessage;

/**
 *  Отправитель.
 *  Может быть реализована своя интеграция Rest, Kafka, gRPC и т.д.
 */
public interface Submitter {

    String getName();

    void submit(OutBoxMessage<?> message);

}
