package ru.spbstu.api.impl;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import ru.spbstu.api.AbstractApiClient;
import ru.spbstu.model.AggregatedData;
import ru.spbstu.model.dto.news.NewsApiResponse;
import ru.spbstu.service.IdGenerator;
import ru.spbstu.service.TimestampProvider;

/** Реализация API клиента для получения новостей. */
public class NewsApiClient extends AbstractApiClient {

    private static final String BASE_URL = "https://newsapi.org/v2/top-headlines";

    private final String apiKey;

    public NewsApiClient(IdGenerator idGenerator, TimestampProvider timestampProvider, String apiKey) {
        super(idGenerator, timestampProvider);
        this.apiKey = apiKey;
    }

    @Override
    public String getApiName() {
        return "newsapi";
    }

    @Override
    public AggregatedData fetchData(Map<String, String> params) throws IOException {
        Map<String, String> allParams = mergeParams(params);

        allParams.put("apiKey", apiKey);

        try {
            String url = buildUrl(BASE_URL, allParams);
            String rawJson = fetchRawJson(url, allParams);

            NewsApiResponse response = OBJECT_MAPPER.readValue(rawJson, NewsApiResponse.class);
            return createAggregatedData(response);
        } catch (IOException e) {
            throw new IOException("Error: failed to fetch news data: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, String> getDefaultParams() {
        Map<String, String> params = new HashMap<>();
        params.put("country", "us");
        params.put("category", "technology");
        params.put("pageSize", "5");
        params.put("page", "1");
        return params;
    }
}