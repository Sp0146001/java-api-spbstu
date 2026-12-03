package ru.spbstu.api.impl;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import ru.spbstu.model.AggregatedData;
import ru.spbstu.model.dto.crypto.CryptoPrice;
import ru.spbstu.service.IdGenerator;
import ru.spbstu.service.TimestampProvider;

class CoinGeckoClientTest {
    @Test
    @SuppressWarnings("unchecked")
    void testFetchDataJsonParsing() {
        IdGenerator idGenMock = Mockito.mock(IdGenerator.class);
        Mockito.when(idGenMock.generate()).thenReturn("test-id");
        TimestampProvider timeProvMock = Mockito.mock(TimestampProvider.class);
        Mockito.when(timeProvMock.getCurrent()).thenReturn("2026-12-04T02:33:00Z");

        String fakeResponse = """
    {
      "bitcoin" : {
        "usd": 15.0, "usd_market_cap": 0.0, "usd_24h_vol": 0.0, "usd_24h_change": 0.0,
        "eur": 90.0, "eur_market_cap": 0.0, "eur_24h_vol": 0.0, "eur_24h_change": 0.0,
        "rub": 100.0, "rub_market_cap": 0.0, "rub_24h_vol": 0.0, "rub_24h_change": 0.0, "btc": 0.0
      }
    }
    """;

        CoinGeckoClient testClient = new CoinGeckoClient(idGenMock, timeProvMock) {
            @Override
            protected String fetchRawJson(String url, Map<String, String> params) {
                return fakeResponse;
            }
        };

        try {
            AggregatedData result = testClient.fetchData(new HashMap<>());
            Assertions.assertEquals("test-id", result.id());
            Assertions.assertEquals("coingecko", result.source());

            Map<String, CryptoPrice> cryptoMap = (Map<String, CryptoPrice>) result.data();
            Assertions.assertEquals(15.0, cryptoMap.get("bitcoin").usd());
            Assertions.assertEquals(100.0, cryptoMap.get("bitcoin").rub());
        } catch (IOException e) {
            Assertions.fail("Ошибка при тестировании: " + e.getMessage());
        }
    }
}