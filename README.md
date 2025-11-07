# Transactional outbox starter

## Описание

> Пример паттерна Transactional outbox, реализация повторных отправок в случае сбоя.
> Настройка эмуляции отправителя сообщений с нестабильным каналом связи.
> Гарантии доставки at-least-once (как минимум один раз)
> Восстановление работы сервиса после сбоя либо повторное вычитывание сбойных сообщений и их отправке.

- **OutBoxScheduled** - планирует отправку сообщения в другой сервис
- **OutBoxProcessing** - выполняет отправку получив событие после основного коммита транзакции.
- **OutboxRestore** - отправляет повторно сообщения со сбоем
- **OutboxRepublished** - публикует событие восстановленное для отправки 
- **Submitter** - контракт отправителя сообщения

## Поставленные задачи
 - [x] миграция для таблиц если их нет при старте.
 - [x] конфигурация для бинов.
 - [x] OutboxScheduled OutboxProcessingNow
 - [x] настройка правил повторной отправки
 - [x] реализация запуска в нескольких экземплярах

## Настройка 

### Настраиваем конфигурацию приложения

```yaml
# application.yml
outbox:
  default-submitter-enabled: true
  default-with-error: false
  flow-settings:
    example_submitter:
      name: example_flow_setting
      max-count-attempt: 4
      next-attempt-times:
        1: 30
        2: 60
        3: 90
  submitters:
    - name: example_submitter
      flow-settings: example_flow_setting
```

### Правило отправки события в другие системы 

Пример двух интеграций после создания заказа.

```java
@Component
public class AfterOrderCreatedRule {

    private final ApplicationEventPublisher applicationEventPublisher;

    public AfterOrderCreatedRule(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @EventListener
    @Transactional
    public void handler(OrderCreatedEvent event) {
        OrderCreatedEvent orderCreatedEvent = new OrderCreatedEvent(
                event.orderId(),
                event.orderNumber(),
                event.orderStatus(),
                event.orderDate());

        OutBoxMessage<OrderCreatedEvent> orderCreatedEventToDelivery =
                OutBoxMessage.create("delivery_submitter", event.orderId(), orderCreatedEvent);
        applicationEventPublisher.publishEvent(orderCreatedEventToDelivery);

        OutBoxMessage<OrderCreatedEvent> orderCreatedEventToNotification =
                OutBoxMessage.create("user_notification_submitter", event.orderId(), orderCreatedEvent);
        applicationEventPublisher.publishEvent(orderCreatedEventToNotification);
    }

}
```

### Отправка сообщений попытка которых не прошла с первого раза

```java
@Component
public class OutboxScheduler {

    private final OutboxRestore outboxRestore;

    public OutboxScheduler(OutboxRestore outboxRestore) {
        this.outboxRestore = outboxRestore;
    }

    @Scheduled(fixedRate = 12000, initialDelay = 1000)
    public void process() {
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        CompletableFuture<Void> future = CompletableFuture.runAsync(outboxRestore::execute, executorService);
        try {
            future.get();
        } catch (Exception e) {
            //  todo ваша обработка исключения
        }
    }
}
```