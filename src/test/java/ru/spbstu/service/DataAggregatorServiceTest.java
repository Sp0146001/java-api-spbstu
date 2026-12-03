package ru.spbstu.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.spbstu.api.ApiClient;
import ru.spbstu.api.ApiClientFactory;
import ru.spbstu.model.AggregatedData;
import ru.spbstu.model.ApiRequestConfig;

@ExtendWith(MockitoExtension.class)
class DataAggregatorServiceTest {

    @Mock
    private ApiClientFactory clientFactory;

    @Mock
    private ApiClient apiClient;

    @InjectMocks
    private DataAggregatorService service;

    @Test
    void aggregateFromApi_ShouldReturnData() {
        ApiRequestConfig config = new ApiRequestConfig("test", Map.of("key", "val"));
        AggregatedData expected = new AggregatedData("1", "test", "time", "data");

        try {
            when(clientFactory.getClient("test")).thenReturn(apiClient);
            when(apiClient.fetchData(config.params())).thenReturn(expected);

            AggregatedData result = service.aggregateFromApi(config);
            assertEquals(expected, result);
        } catch (IOException e) {
            fail("Test failed due to IOException: " + e.getMessage());
        }
    }

    @Test
    void aggregateFromApi_ShouldThrowException_WhenApiNotFound() {
        ApiRequestConfig config = new ApiRequestConfig("unknown", Map.of());
        when(clientFactory.getClient("unknown")).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> service.aggregateFromApi(config));
    }

    @Test
    void aggregateFromApis_ShouldCatchExceptionAndContinue() {
        ApiRequestConfig config1 = new ApiRequestConfig("api1", Map.of("param", "val1"));
        ApiRequestConfig config2 = new ApiRequestConfig("api2", Map.of("param", "val2"));
        AggregatedData data2 = new AggregatedData("2", "api2", "time", "data");

        try {
            when(clientFactory.getClient("api1")).thenReturn(apiClient);
            when(clientFactory.getClient("api2")).thenReturn(apiClient);

            when(apiClient.fetchData(config1.params())).thenThrow(new IOException("Network error"));
            when(apiClient.fetchData(config2.params())).thenReturn(data2);

            List<AggregatedData> result = service.aggregateFromApis(List.of(config1, config2));

            assertEquals(1, result.size());
            assertEquals(data2, result.getFirst());
        } catch (IOException e) {
            fail("Test failed due to IOException: " + e.getMessage());
        }
    }
}