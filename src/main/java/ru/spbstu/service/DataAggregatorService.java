package ru.spbstu.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.spbstu.api.ApiClient;
import ru.spbstu.api.ApiClientFactory;
import ru.spbstu.model.AggregatedData;
import ru.spbstu.model.ApiRequestConfig;

/** Главный обработчик запросов к API. */
public class DataAggregatorService {


    private static final Logger log = LoggerFactory.getLogger(DataAggregatorService.class);

    private final ApiClientFactory clientFactory;


    public DataAggregatorService(ApiClientFactory clientFactory) {
        this.clientFactory = clientFactory;
    }

    /**
     * берет данные с конкретного АПИ
     */
    public AggregatedData aggregateFromApi(ApiRequestConfig config) throws IOException {
        ApiClient client = clientFactory.getClient(config.apiName());
        if (client == null) {
            log.error("Error: in service: API '{}' not found!", config.apiName());
            throw new IOException("Error: in  service: API '" + config.apiName() + "' not found!");
        }

        try {
            return client.fetchData(config.params());
        } catch (IOException e) {
            log.error("Error: when parsing API in service ({}): {}", config.apiName(), e.getMessage());
            throw new IOException(
                    "Error: when parsing API in service (" + config.apiName() + "): " + e.getMessage(), e);
        }
    }

    /**
     * берет данные со списка АПИ.
     */
    public List<AggregatedData> aggregateFromApis(List<ApiRequestConfig> apiList) {
        List<AggregatedData> results = new ArrayList<>();

        for (var config : apiList) {
            String apiName = config.apiName();

            try {
                AggregatedData data = aggregateFromApi(config);
                results.add(data);
            } catch (IOException e) {

                log.error("Error: when fetching data from {}: {}", apiName, e.getMessage());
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