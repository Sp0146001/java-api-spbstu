package ru.spbstu.api;

import java.io.IOException;
import java.util.Map;
import ru.spbstu.model.AggregatedData;

/** Интерфейс для получения информации от API. */
public interface ApiClient {
    String getApiName();

    AggregatedData fetchData(Map<String, String> params) throws IOException;

    Map<String, String> getDefaultParams();
}