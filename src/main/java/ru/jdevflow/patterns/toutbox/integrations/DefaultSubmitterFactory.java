package ru.jdevflow.patterns.toutbox.integrations;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.jdevflow.patterns.toutbox.Submitter;
import ru.jdevflow.patterns.toutbox.SubmitterFactory;
import ru.jdevflow.patterns.toutbox.configuration.FlowSettings;
import ru.jdevflow.patterns.toutbox.configuration.OutboxProperties;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class DefaultSubmitterFactory implements SubmitterFactory {

    private static final Logger log = LoggerFactory.getLogger(DefaultSubmitterFactory.class);
    private final Map<String, Submitter> submittersMap = new ConcurrentHashMap<>();

    public DefaultSubmitterFactory(List<Submitter> submitters, OutboxProperties outboxProperties) {
        for (Submitter submitter : submitters) {
            Optional<FlowSettings> flowSettingsOpt = outboxProperties.getFlowSettings().values().stream()
                    .filter(flowSettings -> submitter.getName().equals(flowSettings.getName()))
                    .findFirst();

            if (flowSettingsOpt.isEmpty()) {
                log.warn("Flow settings for submitter '{}' not found", submitter.getName());
            }
            submittersMap.put(submitter.getName(), submitter);
        }
    }

    @Override
    public Submitter getSubmitter(String submitterName) throws IllegalArgumentException {
        Submitter submitter = submittersMap.get(submitterName);
        if (submitter == null) {
            throw new IllegalArgumentException("Unknown submitter name: " + submitterName);
        }
        return submitter;
    }
}
