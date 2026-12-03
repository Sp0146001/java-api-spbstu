package ru.spbstu.api.impl;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import ru.spbstu.model.AggregatedData;
import ru.spbstu.model.dto.news.NewsApiResponse;
import ru.spbstu.service.IdGenerator;
import ru.spbstu.service.TimestampProvider;

class NewsApiClientTest {
    @Test
    void testFetchData() {
        IdGenerator idGenMock = Mockito.mock(IdGenerator.class);
        Mockito.when(idGenMock.generate()).thenReturn("test-id");
        TimestampProvider timeProvMock = Mockito.mock(TimestampProvider.class);
        Mockito.when(timeProvMock.getCurrent()).thenReturn("2026-12-04T02:33:00Z");

        String fakeResponse = """
      {
        "status": "ok", "totalResults": 1,
        "articles": [ { "author": "Mr.Tester", "title": "Test" } ]
      }
    """;

        NewsApiClient testClient = new NewsApiClient(idGenMock, timeProvMock, "fake-key") {
            @Override
            protected String fetchRawJson(String url, Map<String, String> params) {
                return fakeResponse;
            }
        };

        try {
            AggregatedData result = testClient.fetchData(new HashMap<>());
            Assertions.assertEquals("newsapi", result.source());
            NewsApiResponse data = (NewsApiResponse) result.data();
            Assertions.assertEquals("Mr.Tester", data.articles().getFirst().author());
        } catch (IOException e) {
            Assertions.fail("Ошибка: " + e.getMessage());
        }
    }
}