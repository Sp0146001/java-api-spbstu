package ru.spbstu.api.impl;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import ru.spbstu.model.AggregatedData;
import ru.spbstu.model.dto.currency.CurrencyResponse;
import ru.spbstu.service.IdGenerator;
import ru.spbstu.service.TimestampProvider;

class FrankfurterClientTest {
    @Test
    void testFetchData() {
        IdGenerator idGenMock = Mockito.mock(IdGenerator.class);
        Mockito.when(idGenMock.generate()).thenReturn("test-id");
        TimestampProvider timeProvMock = Mockito.mock(TimestampProvider.class);
        Mockito.when(timeProvMock.getCurrent()).thenReturn("2026-04-28T15:38:00Z");

        String fakeResponse = """
      {
        "amount": 1.0, "base": "USD", "date": "2026-04-28",
        "rates": { "EUR": 0.92, "GBP": 0.79 }
      }
    """;

        FrankfurterClient testClient = new FrankfurterClient(idGenMock, timeProvMock) {
            @Override
            protected String fetchRawJson(String url, Map<String, String> params) {
                return fakeResponse;
            }
        };

        try {
            AggregatedData result = testClient.fetchData(new HashMap<>());
            Assertions.assertEquals("frankfurter", result.source());
            CurrencyResponse data = (CurrencyResponse) result.data();
            Assertions.assertEquals(0.92, data.rates().get("EUR"));
        } catch (IOException e) {
            Assertions.fail("Ошибка: " + e.getMessage());
        }
    }
}