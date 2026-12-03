package ru.spbstu.controller;

import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.spbstu.io.DataReader;
import ru.spbstu.model.AggregatedData;

@WebMvcTest(DataController.class)
class DataControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DataReader dataReader;

    private final String filePath = "data.json";

    @Test
    void getData_ShouldReturnFilteredData() {
        AggregatedData data1 = new AggregatedData("1", "coingecko", "2026-12-02T10:00:00", "{}");
        AggregatedData data2 = new AggregatedData("2", "newsapi", "2026-12-02T10:00:00", "{}");
        try {
            when(dataReader.read(filePath)).thenReturn(List.of(data1, data2));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        try {
            mockMvc.perform(get("/data").param("source", "coingecko"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].id").value("1"))
                    .andExpect(jsonPath("$[0].source").value("coingecko"));
        } catch (Exception e) {
            fail("Test failed due to exception: " + e.getMessage());
        }
    }

    @Test
    void getData_ShouldReturnAllData_WhenNoSourceFilter() {
        AggregatedData data1 = new AggregatedData("1", "coingecko", "2026-12-02T10:00:00", "{}");
        try {
            when(dataReader.read(filePath)).thenReturn(List.of(data1));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        try {
            mockMvc.perform(get("/data"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].source").value("coingecko"));
        } catch (Exception e) {
            fail("Test failed due to exception: " + e.getMessage());
        }
    }
}