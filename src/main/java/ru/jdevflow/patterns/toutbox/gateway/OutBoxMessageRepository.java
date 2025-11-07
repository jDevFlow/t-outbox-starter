package ru.jdevflow.patterns.toutbox.gateway;

import ru.jdevflow.patterns.toutbox.dto.OutBoxMessage;
import java.util.List;

public interface OutBoxMessageRepository {

    void save(OutBoxMessage<?> outBoxMessage);

    void update(OutBoxMessage<?> outBoxMessage);

    void delete(OutBoxMessage<?> outBoxMessage);


    <T> List<OutBoxMessage<T>> findAll(Class<T> classPayload,
                                       String status,
                                       String invocation,
                                       int limitRecordCount,
                                       int maxAttempts);
}
