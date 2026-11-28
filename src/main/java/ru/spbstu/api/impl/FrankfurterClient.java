package ru.spbstu.api.impl;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import ru.spbstu.api.AbstractApiClient;
import ru.spbstu.model.AggregatedData;
import ru.spbstu.model.dto.currency.CurrencyResponse;
import ru.spbstu.service.IdGenerator;
import ru.spbstu.service.TimestampProvider;

/** Реализация API клиента для получения курсов валют от Frankfurter. */
public class FrankfurterClient extends AbstractApiClient {

    private static final String BASE_URL = "https://api.frankfurter.app/latest";

    public FrankfurterClient(IdGenerator idGenerator, TimestampProvider timestampProvider) {
        super(idGenerator, timestampProvider);
    }

    @Override
    public String getApiName() {
        return "frankfurter";
    }

    @Override
    public AggregatedData fetchData(Map<String, String> params) throws IOException {
        try {
            Map<String, String> merged = mergeParams(params);
            String url = buildUrl(BASE_URL, merged);
            String rawJson = fetchRawJson(url, merged);

            CurrencyResponse response = OBJECT_MAPPER.readValue(rawJson, CurrencyResponse.class);
            return createAggregatedData(response);
        } catch (IOException e) {
            throw new IOException("Error: when fetching currency data: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, String> getDefaultParams() {
        Map<String, String> params = new HashMap<>();
        params.put("from", "USD");
        return params;
    }
}