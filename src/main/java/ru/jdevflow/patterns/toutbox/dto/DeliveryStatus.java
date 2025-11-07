package ru.jdevflow.patterns.toutbox.dto;

/**
 * Фазы доставки сообщения
 * Новое, в процессе отправки, опубликовано, сбой отправки.
 */
public enum DeliveryStatus {
    NEW,
    RESTORE,
    PROCESSING,
    PUBLISHED,
    FAILED;
}
