package ru.spbstu.api;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import ru.spbstu.api.impl.CoinGeckoClient;
import ru.spbstu.api.impl.FrankfurterClient;
import ru.spbstu.api.impl.NewsApiClient;
import ru.spbstu.service.IdGenerator;
import ru.spbstu.service.TimestampProvider;

/** Фабрика для получения одной из реализаций ApiClient. */
public class ApiClientFactory {

    private final Map<String, ApiClient> clients = new HashMap<>();

    /**
     * Основной конструктор.
     *
     * @param idGenerator генератор уникального id
     * @param timestampProvider поставщик текущего времени
     * @param newsApiKey API-ключ для сервиса новостей (читается из конфигурации)
     */
    public ApiClientFactory(IdGenerator idGenerator, TimestampProvider timestampProvider, String newsApiKey) {
        registerClient(new FrankfurterClient(idGenerator, timestampProvider));
        registerClient(new CoinGeckoClient(idGenerator, timestampProvider));

        registerClient(new NewsApiClient(idGenerator, timestampProvider, newsApiKey));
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