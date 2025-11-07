package ru.jdevflow.patterns.toutbox.configuration;

import ru.jdevflow.patterns.toutbox.OutBoxProcessing;
import ru.jdevflow.patterns.toutbox.OutBoxScheduled;
import ru.jdevflow.patterns.toutbox.OutboxRepublished;
import ru.jdevflow.patterns.toutbox.Submitter;
import ru.jdevflow.patterns.toutbox.SubmitterFactory;
import ru.jdevflow.patterns.toutbox.gateway.JdbcClientOutBoxMessageRepository;
import ru.jdevflow.patterns.toutbox.gateway.OutBoxMessageRepository;
import ru.jdevflow.patterns.toutbox.handlers.TOutBoxProcessing;
import ru.jdevflow.patterns.toutbox.handlers.TOutBoxScheduled;
import ru.jdevflow.patterns.toutbox.handlers.TOutboxRepublished;
import ru.jdevflow.patterns.toutbox.integrations.DefaultSubmitterFactory;
import ru.jdevflow.patterns.toutbox.integrations.StubSubmitter;
import ru.jdevflow.patterns.toutbox.providers.DefaultFlowSettingsProvider;
import ru.jdevflow.patterns.toutbox.providers.FlowSettingsProvider;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

@Configuration
@EnableConfigurationProperties(OutboxProperties.class)
public class SubmitterAutoConfiguration {

    @Bean
    public FlowSettingsProvider flowSettingsProvider(
            OutboxProperties outboxProperties) {
        return directionName -> outboxProperties.getFlowSettings()
                .get(directionName);
    }

    @Bean
    public DefaultFlowSettingsProvider defaultFlowSettingsProvider(OutboxProperties outboxProperties) {
        return outboxProperties::getDefaultFlowSettings;
    }

    @Bean
    @ConditionalOnBooleanProperty(name = "outbox.default-submitter-enabled")
    public Submitter defaultSubmitter(OutboxProperties outboxProperties) {
        return new StubSubmitter(outboxProperties);
    }

    @Bean
    public OutBoxMessageRepository outBoxMessageRepository(JdbcClient jdbcClient) {
        return new JdbcClientOutBoxMessageRepository(jdbcClient);
    }

    @Bean
    public OutBoxScheduled outBoxScheduled(OutBoxMessageRepository outBoxMessageRepository) {
        return new TOutBoxScheduled(outBoxMessageRepository);
    }

    @Bean
    public SubmitterFactory submitterFactory(List<Submitter> submitters, OutboxProperties outboxProperties) {
        return new DefaultSubmitterFactory(submitters, outboxProperties);
    }

    @Bean
    public OutBoxProcessing outBoxProcessingNow(OutBoxMessageRepository outBoxMessageRepository,
                                                SubmitterFactory submitterFactory,
                                                @Qualifier("defaultSubmitter") Submitter defaultSubmitter,
                                                FlowSettingsProvider flowSettingsProvider,
                                                DefaultFlowSettingsProvider defaultFlowSettingsProvider) {
        return new TOutBoxProcessing(
                outBoxMessageRepository,
                submitterFactory,
                defaultSubmitter,
                flowSettingsProvider,
                defaultFlowSettingsProvider);
    }

    @Bean
    public OutboxRepublished outboxRepublished(ApplicationEventPublisher publisher) {
        return new TOutboxRepublished(publisher);
    }

}
