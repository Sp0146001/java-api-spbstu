package ru.spbstu.api;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Фабрика для получения одной из реализаций ApiClient. */
@Component
public class ApiClientFactory {

    private final Map<String, ApiClient> clients = new HashMap<>();

    // Spring найдет все бины, передаст их списком
    public ApiClientFactory(List<ApiClient> apiClients) {
        for (ApiClient client : apiClients) {
            registerClient(client);
        }
    }

    public void registerClient(ApiClient client) {
        clients.put(client.getApiName(), client);
    }

    public ApiClient getClient(String apiName) {
        return clients.get(apiName);
    }

}