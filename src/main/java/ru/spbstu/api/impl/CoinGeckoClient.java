package ru.spbstu.api.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import ru.spbstu.api.AbstractApiClient;
import ru.spbstu.model.AggregatedData;
import ru.spbstu.model.dto.crypto.CryptoPrice;
import ru.spbstu.service.IdGenerator;
import ru.spbstu.service.TimestampProvider;

/** Реализация API клиента для получения сведений о криптовалюте. */
public class CoinGeckoClient extends AbstractApiClient {

    private static final String BASE_URL = "https://api.coingecko.com/api/v3/simple/price";

    public CoinGeckoClient(IdGenerator idGenerator, TimestampProvider timestampProvider) {
        super(idGenerator, timestampProvider);
    }

    @Override
    public String getApiName() {
        return "coingecko";
    }

    @Override
    public AggregatedData fetchData(Map<String, String> params) throws IOException {
        try {
            Map<String, String> merged = mergeParams(params);
            String url = buildUrl(BASE_URL, merged);
            String rawJson = fetchRawJson(url, merged);

            Map<String, CryptoPrice> response =
                    OBJECT_MAPPER.readValue(rawJson, new TypeReference<>() {});

            return createAggregatedData(response);
        } catch (IOException e) {
            throw new IOException("Error: when fetching data:" + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, String> getDefaultParams() {
        Map<String, String> params = new HashMap<>();
        params.put("ids", "bitcoin,ethereum");
        params.put("vs_currencies", "usd,eur,rub");
        params.put("include_market_cap", "false");
        params.put("include_24hr_vol", "false");
        params.put("include_24hr_change", "true");
        return params;
    }
}