package ru.spbstu.service;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/** Предоставляет доступ к текущему времени. */
public class TimestampProvider {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    public String getCurrent() {
        return ZonedDateTime.now().format(FORMATTER);
    }
}