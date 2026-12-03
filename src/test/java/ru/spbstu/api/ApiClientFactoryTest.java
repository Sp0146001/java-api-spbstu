package ru.spbstu.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import ru.spbstu.api.impl.CoinGeckoClient;
import ru.spbstu.api.impl.FrankfurterClient;
import ru.spbstu.api.impl.NewsApiClient;
import ru.spbstu.service.IdGenerator;
import ru.spbstu.service.TimestampProvider;

class ApiClientFactoryTest {
    @Test
    void testFactoryRegistration() {
        IdGenerator id = new IdGenerator();
        TimestampProvider tp = new TimestampProvider();

        List<ApiClient> clients = List.of(
                new CoinGeckoClient(id, tp),
                new FrankfurterClient(id, tp),
                new NewsApiClient(id, tp, "key")
        );

        ApiClientFactory factory = new ApiClientFactory(clients);

        assertTrue(factory.hasApi("coingecko"));
        assertTrue(factory.hasApi("frankfurter"));
        assertTrue(factory.hasApi("newsapi"));
        assertEquals(3, factory.getAvailableApis().size());
    }
}