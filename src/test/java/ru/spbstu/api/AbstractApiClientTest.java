package ru.spbstu.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.Map;
import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import ru.spbstu.model.AggregatedData;
import ru.spbstu.service.IdGenerator;
import ru.spbstu.service.TimestampProvider;

class AbstractApiClientTest {

    private TestApiClient client;
    private OkHttpClient mockHttpClient;
    private Call mockCall;
    private Response mockResponse;

    // Создаем конкретную реализацию для теста абстрактного класса
    static class TestApiClient extends AbstractApiClient {
        public TestApiClient(IdGenerator id, TimestampProvider tp) {
            super(id, tp);
        }
        @Override
        public String getApiName() { return "test"; }
        @Override
        public AggregatedData fetchData(Map<String, String> params) { return null; }
        @Override
        public Map<String, String> getDefaultParams() { return Map.of(); }
    }

    @BeforeEach
    void setUp() {
        client = new TestApiClient(new IdGenerator(), new TimestampProvider());

        // Мок OkHttp
        mockHttpClient = mock(OkHttpClient.class);
        mockCall = mock(Call.class);
        mockResponse = mock(Response.class);

        // Подмена клиента на мок через рефлексию
        ReflectionTestUtils.setField(client, "httpClient", mockHttpClient);
    }

    @Test
    void buildUrl_ShouldReturnBaseUrl_WhenParamsEmpty() {
        assertEquals("http://test.com", client.buildUrl("http://test.com", null));
        assertEquals("http://test.com", client.buildUrl("http://test.com", Map.of()));
    }

    @Test
    void buildUrl_ShouldAppendParams() {
        // Cборка URL, так как OkHttp добавляет слеш в конце
        String url = client.buildUrl("http://test.com/api", Map.of("key", "value"));
        assertEquals("http://test.com/api?key=value", url);
    }

    @Test
    void fetchRawJson_ShouldReturnBody_OnSuccess() {
        try {
            ResponseBody mockBody = mock(ResponseBody.class);
            when(mockHttpClient.newCall(any())).thenReturn(mockCall);
            when(mockCall.execute()).thenReturn(mockResponse);
            when(mockResponse.isSuccessful()).thenReturn(true);
            when(mockResponse.body()).thenReturn(mockBody);
            when(mockBody.string()).thenReturn("{\"data\":\"ok\"}");

            String result = client.fetchRawJson("http://test.com", Map.of("apiKey", "secret"));

            assertEquals("{\"data\":\"ok\"}", result);
        } catch (Exception e) {
            fail("Test failed: " + e.getMessage());
        }
    }

    @Test
    void fetchRawJson_ShouldThrow_On429() {
        try {
            when(mockHttpClient.newCall(any())).thenReturn(mockCall);
            when(mockCall.execute()).thenReturn(mockResponse);
            when(mockResponse.isSuccessful()).thenReturn(false);
            when(mockResponse.code()).thenReturn(429);

            client.fetchRawJson("http://test.com", Map.of());
            fail("Should have thrown IOException");
        } catch (IOException e) {
            assertTrue(e.getMessage().contains("429"));
        } catch (Exception e) {
            fail("Unexpected exception type");
        }
    }

    @Test
    void fetchRawJson_ShouldThrow_OnEmptyBody() {
        try {
            ResponseBody mockBody = mock(ResponseBody.class);
            when(mockHttpClient.newCall(any())).thenReturn(mockCall);
            when(mockCall.execute()).thenReturn(mockResponse);
            when(mockResponse.isSuccessful()).thenReturn(true);
            when(mockResponse.body()).thenReturn(mockBody);
            when(mockBody.string()).thenReturn("");

            client.fetchRawJson("http://test.com", Map.of());
            fail("Should have thrown IOException");
        } catch (IOException e) {
            assertTrue(e.getMessage().contains("empty"));
        } catch (Exception e) {
            fail("Unexpected exception type");
        }
    }
}