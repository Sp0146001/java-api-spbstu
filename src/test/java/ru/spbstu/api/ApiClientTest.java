package ru.spbstu.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;
import ru.spbstu.api.impl.CoinGeckoClient;
import ru.spbstu.api.impl.FrankfurterClient;
import ru.spbstu.api.impl.NewsApiClient;
import ru.spbstu.service.IdGenerator;
import ru.spbstu.service.TimestampProvider;

class ApiClientsTest {
    private final IdGenerator id = new IdGenerator();
    private final TimestampProvider tp = new TimestampProvider();

    @Test
    void testCoinGeckoParams() {
        CoinGeckoClient client = new CoinGeckoClient(id, tp);
        assertEquals("coingecko", client.getApiName());
        assertFalse(client.getDefaultParams().isEmpty());
    }

    @Test
    void testFrankfurterParams() {
        FrankfurterClient client = new FrankfurterClient(id, tp);
        assertEquals("frankfurter", client.getApiName());
        assertFalse(client.getDefaultParams().isEmpty());
    }

    @Test
    void testNewsApiParams() {
        NewsApiClient client = new NewsApiClient(id, tp, "key");
        assertEquals("newsapi", client.getApiName());
        assertFalse(client.getDefaultParams().isEmpty());
    }
}