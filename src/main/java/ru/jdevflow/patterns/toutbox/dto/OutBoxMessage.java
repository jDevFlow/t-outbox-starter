package ru.jdevflow.patterns.toutbox.dto;

import ru.jdevflow.patterns.toutbox.configuration.FlowSettings;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;

public class OutBoxMessage<T> {

    /* Технический ключ для записи в БД */
    private UUID id;
    /* Уникальный запрос процесса/операции */
    private String uniqueRequestId;
    /* Версия для оптимистичных блокировок */
    private int version;
    /* Вызов интеграции после события */
    private String invocation;
    private Instant lastAttemptTime;
    private Instant nextAttemptTime;
    private int attempts;
    private T payload;
    /* NEW, PROCESSING, PUBLISHED, FAILED */
    private DeliveryStatus status;
    private Instant createdAt;
    private Instant updatedAt;

    public Class<?> getClassPayload() {
        return payload.getClass();
    }

    public static <T> OutBoxMessage<T> create(String invocation, String uniqueRequestId, T payload) {
        return new OutBoxMessage<>(invocation, uniqueRequestId, payload);
    }

    public OutBoxMessage() {
    }

    public void processing() {
        setStatus(DeliveryStatus.PROCESSING);
        setUpdatedAt(Instant.now());
        setLastAttemptTime(Instant.now());
        setAttempts(getAttempts() + 1);
        setVersion(getVersion() + 1);
    }

    public void published() {
        setStatus(DeliveryStatus.PUBLISHED);
        setVersion(getVersion() + 1);
    }

    public void failed(String directionChanel,
                       Function<String, FlowSettings> flowSettingsProvider,
                       Supplier<FlowSettings> defaultFlowSettingsProvider) {
        setStatus(DeliveryStatus.FAILED);
        setNextAttemptTime(calculateNextAttemptTime(
                directionChanel,
                flowSettingsProvider,
                defaultFlowSettingsProvider));

        setVersion(getVersion() + 1);
    }

    private Instant calculateNextAttemptTime(String directionChanel,
                                             Function<String, FlowSettings> flowSettingsProvider,
                                             Supplier<FlowSettings> defaultFlowSettingsProvider) {
        Optional<FlowSettings> flowSettingsOpt = Optional.ofNullable(flowSettingsProvider.apply(directionChanel));
        if (flowSettingsOpt.isPresent()) {
            return Instant.now().plusSeconds(flowSettingsOpt.get().getNextAttemptTimes().get(getAttempts()));
        }
        return Instant.now().plusSeconds(
                defaultFlowSettingsProvider.get().getNextAttemptTimes().get(getAttempts()));
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUniqueRequestId() {
        return uniqueRequestId;
    }

    public void setUniqueRequestId(String uniqueRequestId) {
        this.uniqueRequestId = uniqueRequestId;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public String getInvocation() {
        return invocation;
    }

    public void setInvocation(String invocation) {
        this.invocation = invocation;
    }

    public Instant getLastAttemptTime() {
        return lastAttemptTime;
    }

    public void setLastAttemptTime(Instant lastAttemptTime) {
        this.lastAttemptTime = lastAttemptTime;
    }

    public Instant getNextAttemptTime() {
        return nextAttemptTime;
    }

    public void setNextAttemptTime(Instant nextAttemptTime) {
        this.nextAttemptTime = nextAttemptTime;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }

    public T getPayload() {
        return payload;
    }

    public void setPayload(T payload) {
        this.payload = payload;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public void setStatus(DeliveryStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    OutBoxMessage(String invocation, String uniqueRequestId, T payload) {
        this.id = UUID.randomUUID();
        this.uniqueRequestId = uniqueRequestId;
        this.invocation = invocation;
        this.payload = payload;
        this.status = DeliveryStatus.NEW;
        this.createdAt = Instant.now();
    }

    @Override
    public String toString() {
        return "OutBoxMessage{" +
                "id=" + id +
                ", uniqueRequestId='" + uniqueRequestId + '\'' +
                ", version=" + version +
                ", invocation='" + invocation + '\'' +
                ", lastAttemptTime=" + lastAttemptTime +
                ", nextAttemptTime=" + nextAttemptTime +
                ", attempts=" + attempts +
                ", payload=" + payload +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
