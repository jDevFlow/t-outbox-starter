package ru.jdevflow.patterns.toutbox.integrations;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.jdevflow.patterns.toutbox.Submitter;
import ru.jdevflow.patterns.toutbox.configuration.OutboxProperties;
import ru.jdevflow.patterns.toutbox.dto.OutBoxMessage;

import java.util.random.RandomGenerator;

/**
 * Используется для тестов или когда нечего подставить.
 * НЕ использовать в PRODUCTION.
 */
public class StubSubmitter implements Submitter {

    private static final Logger log = LoggerFactory.getLogger(StubSubmitter.class);
    private static final String SUBMITTER_NAME = "stub";

    private final RandomGenerator randomGenerator = RandomGenerator.getDefault();
    private final OutboxProperties outboxProperties;

    public StubSubmitter(OutboxProperties outboxProperties) {
        this.outboxProperties = outboxProperties;
    }

    @Override
    public String getName() {
        return SUBMITTER_NAME;
    }

    @Override
    public void submit(OutBoxMessage<?> message) {
        if (!outboxProperties.isDefaultWithError() || randomGenerator.nextBoolean()) {
            log.info("StubSubmitter submitted: {}", message);
        } else {
            throw new RuntimeException("StubSubmitter could not submitted");
        }
    }
}
