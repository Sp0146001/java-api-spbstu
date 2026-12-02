package ru.spbstu.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service; // <--- ВАЖНО: импорт сервиса
import ru.spbstu.api.ApiClient;
import ru.spbstu.api.ApiClientFactory;
import ru.spbstu.model.AggregatedData;
import ru.spbstu.model.ApiRequestConfig;

/** Главный обработчик запросов к API. */
@Service // Аннотация для Spring
public class DataAggregatorService {

    private static final Logger log = LoggerFactory.getLogger(DataAggregatorService.class);
    private final ApiClientFactory clientFactory;

    public DataAggregatorService(ApiClientFactory clientFactory) {
        this.clientFactory = clientFactory;
    }

    public AggregatedData aggregateFromApi(ApiRequestConfig config) throws IOException {
        ApiClient client = clientFactory.getClient(config.apiName());
        if (client == null) {
            log.error("API '{}' not found!", config.apiName());
            throw new IllegalArgumentException("API '" + config.apiName() + "' not found!");
        }

        return client.fetchData(config.params());
    }

    public List<AggregatedData> aggregateFromApis(List<ApiRequestConfig> apiList) {
        List<AggregatedData> results = new ArrayList<>();
        for (var config : apiList) {
            try {
                results.add(aggregateFromApi(config));
            } catch (IOException | IllegalArgumentException e) {
                log.error("Error fetching data from {}: {}", config.apiName(), e.getMessage());
            }
        }
        return results;
    }

    public List<String> getAvailableApis() {
        return clientFactory.getAvailableApis();
    }

    public boolean hasApi(String apiName) {
        return clientFactory.hasApi(apiName);
    }
}