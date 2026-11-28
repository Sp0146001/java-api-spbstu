package ru.spbstu.service;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;

/** Предоставляет доступ к текущему времени. */
@Component
public class TimestampProvider {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    public String getCurrent() {
        return ZonedDateTime.now().format(FORMATTER);
    }
}