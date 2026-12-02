package ru.spbstu.model.dto.polling;

import java.util.List;

/** Тело ответа для /polling/status. */
public record PollingStatusResponse(
        boolean running,
        int n,
        int t,
        List<String> activeApis
) {}