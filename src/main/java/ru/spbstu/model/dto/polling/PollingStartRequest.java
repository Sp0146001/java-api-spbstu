package ru.spbstu.model.dto.polling;

import java.util.List;
import java.util.Map;

/** Тело запроса для /polling/start. */
public record PollingStartRequest(List<Task> configs) {

    /** Задача опроса конкретного API с набором параметров. */
    public record Task(String api, Map<String, String> params) {}
}