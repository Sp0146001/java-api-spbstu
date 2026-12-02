package ru.spbstu.api;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/** Фабрика для получения одной из реализаций ApiClient. */
@Component // Spring-бин
public class ApiClientFactory {

    private final Map<String, ApiClient> clients = new HashMap<>();

    // Spring сам найдет все бины, реализующие ApiClient, и передаст их списком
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

    public List<String> getAvailableApis() {
        return new ArrayList<>(clients.keySet());
    }

    public boolean hasApi(String apiName) {
        return clients.containsKey(apiName);
    }
}