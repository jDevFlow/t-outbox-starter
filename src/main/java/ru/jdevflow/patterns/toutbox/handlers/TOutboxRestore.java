package ru.jdevflow.patterns.toutbox.handlers;

import ru.jdevflow.patterns.toutbox.OutboxRepublished;
import ru.jdevflow.patterns.toutbox.OutboxRestore;
import ru.jdevflow.patterns.toutbox.dto.DeliveryStatus;
import ru.jdevflow.patterns.toutbox.dto.OutBoxMessage;
import ru.jdevflow.patterns.toutbox.gateway.OutBoxMessageRepository;
import ru.jdevflow.patterns.toutbox.providers.DefaultFlowSettingsProvider;
import ru.jdevflow.patterns.toutbox.providers.FlowSettingsProvider;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TOutboxRestore implements OutboxRestore {

    private final OutboxRepublished outboxRepublished;
    private final OutBoxMessageRepository outBoxMessageRepository;
    private final FlowSettingsProvider flowSettingsProvider;
    private final DefaultFlowSettingsProvider defaultFlowSettingsProvider;
    private final Map<String, Class<?>> invocationMapRestore;


    public TOutboxRestore(OutboxRepublished outboxRepublished,
                          OutBoxMessageRepository outBoxMessageRepository, FlowSettingsProvider flowSettingsProvider, DefaultFlowSettingsProvider defaultFlowSettingsProvider,
                          Map<String, Class<?>> invocationMapRestore) {
        this.outBoxMessageRepository = outBoxMessageRepository;
        this.flowSettingsProvider = flowSettingsProvider;
        this.defaultFlowSettingsProvider = defaultFlowSettingsProvider;
        this.invocationMapRestore = invocationMapRestore;
        this.outboxRepublished = outboxRepublished;
    }

    @Override
    public void execute() {
        // все сообщения кроме опубликованных в порядки жизненного цикла
        invocationMapRestore.forEach((invocation, classType) -> {
            handleMessages(classType, DeliveryStatus.NEW, invocation);
            handleMessages(classType, DeliveryStatus.PROCESSING, invocation);
            handleMessages(classType, DeliveryStatus.FAILED, invocation);
        });
    }

    private <T> void handleMessages(Class<T> classPayload, DeliveryStatus status, String invocation) {
        List<OutBoxMessage<T>> outBoxMessages;
        outBoxMessages = outBoxMessageRepository.findAll(classPayload,
                        status.name(),
                        invocation,
                        10,
                        getMaxCountAttempt(invocation))
                .stream().toList();
        do {
            outBoxMessages.forEach(outboxRepublished::republish);
            outBoxMessages = outBoxMessageRepository.findAll(classPayload,
                    status.name(),
                    invocation,
                    10,
                    getMaxCountAttempt(invocation));

        } while (!outBoxMessages.isEmpty());
    }

    private int getMaxCountAttempt(String invocation) {
        return Optional.ofNullable(flowSettingsProvider.invoke(invocation))
                .orElse(defaultFlowSettingsProvider.invoke()).getMaxCountAttempt();
    }
}
