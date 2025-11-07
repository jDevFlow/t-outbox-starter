package ru.jdevflow.patterns.toutbox.handlers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.jdevflow.patterns.toutbox.OutBoxScheduled;
import ru.jdevflow.patterns.toutbox.dto.DeliveryStatus;
import ru.jdevflow.patterns.toutbox.dto.OutBoxMessage;
import ru.jdevflow.patterns.toutbox.gateway.OutBoxMessageRepository;
import java.time.Instant;

public class TOutBoxScheduled implements OutBoxScheduled {

    private static final Logger logger = LoggerFactory.getLogger(TOutBoxScheduled.class);

    private final OutBoxMessageRepository outBoxMessageRepository;

    public TOutBoxScheduled(OutBoxMessageRepository outBoxMessageRepository) {
        this.outBoxMessageRepository = outBoxMessageRepository;
    }

    @Override
    public void execute(OutBoxMessage<?> event) {
        if (event.getVersion() == 0 && DeliveryStatus.NEW.equals(event.getStatus())) {
            logger.info("Scheduled event {}", event);
            event.setNextAttemptTime(Instant.now());
            outBoxMessageRepository.save(event);
        }
    }

}
