package ru.spbstu.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
    void getData_ShouldReturnFilteredData() throws Exception {
        AggregatedData data1 = new AggregatedData("1", "coingecko", "2026-12-02T10:00:00", "{}");
        AggregatedData data2 = new AggregatedData("2", "newsapi", "2026-12-02T10:00:00", "{}");
        when(dataReader.read(filePath)).thenReturn(List.of(data1, data2));

        mockMvc.perform(get("/data").param("source", "coingecko"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[0].source").value("coingecko"));
    }

    @Test
    void void_getData_ShouldReturnAllData_WhenNoSourceFilter() throws Exception {
        AggregatedData data1 = new AggregatedData("1", "coingecko", "2026-12-02T10:00:00", "{}");
        when(dataReader.read(filePath)).thenReturn(List.of(data1));

        mockMvc.perform(get("/data"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].source").value("coingecko"));
    }
}