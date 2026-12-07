package ru.spbstu.model.dto.polling;

import java.util.List;
import java.util.Map;

/** Тело запроса для /polling/start. */
public record PollingStartRequest(
        Integer n,
        Integer t,
        List<Task> configs
) {
    public record Task(String api, Map<String, String> params) {}
}