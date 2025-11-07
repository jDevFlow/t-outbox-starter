package ru.jdevflow.patterns.toutbox.handlers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.jdevflow.patterns.toutbox.OutBoxProcessing;
import ru.jdevflow.patterns.toutbox.Submitter;
import ru.jdevflow.patterns.toutbox.SubmitterFactory;
import ru.jdevflow.patterns.toutbox.configuration.FlowSettings;
import ru.jdevflow.patterns.toutbox.dto.DeliveryStatus;
import ru.jdevflow.patterns.toutbox.dto.OutBoxMessage;
import ru.jdevflow.patterns.toutbox.gateway.OutBoxMessageRepository;
import ru.jdevflow.patterns.toutbox.providers.DefaultFlowSettingsProvider;
import ru.jdevflow.patterns.toutbox.providers.FlowSettingsProvider;
import java.time.Instant;
import java.util.Optional;


public class TOutBoxProcessing implements OutBoxProcessing {

    private static final Logger logger = LoggerFactory.getLogger(TOutBoxProcessing.class);

    private final OutBoxMessageRepository outBoxMessageRepository;
    private final SubmitterFactory submitterFactory;
    private final Submitter defaultSubmitter;
    private final FlowSettingsProvider flowSettingsProvider;
    private final DefaultFlowSettingsProvider defaultFlowSettingsProvider;

    public TOutBoxProcessing(OutBoxMessageRepository outBoxMessageRepository,
                             SubmitterFactory submitterFactory, Submitter defaultSubmitter,
                             FlowSettingsProvider flowSettingsProvider, DefaultFlowSettingsProvider defaultFlowSettingsProvider) {
        this.outBoxMessageRepository = outBoxMessageRepository;
        this.submitterFactory = submitterFactory;
        this.defaultSubmitter = defaultSubmitter;
        this.flowSettingsProvider = flowSettingsProvider;
        this.defaultFlowSettingsProvider = defaultFlowSettingsProvider;
    }

    @Override
    public void execute(OutBoxMessage<?> message) {
        logger.info("TOutBoxProcessing received message {}", message);
        String directionChanel = message.getInvocation();
        try {
            message.processing();
            outBoxMessageRepository.update(message);
            submit(directionChanel, message);

            message.published();
            outBoxMessageRepository.update(message);
        } catch (Exception e) {
            message.failed(directionChanel, flowSettingsProvider::invoke, defaultFlowSettingsProvider::invoke);
            outBoxMessageRepository.update(message);
            logger.error("TOutBoxProcessing failed to submit message {}", message, e);
        }
    }

    private void submit(String directionChanel, OutBoxMessage<?> message) {
        try {
            submitterFactory.getSubmitter(directionChanel).submit(message);
        } catch (IllegalArgumentException e) {
            logger.warn("TOutBoxProcessing no submitter found for {}", directionChanel);
            defaultSubmitter.submit(message);
        }
    }

}
