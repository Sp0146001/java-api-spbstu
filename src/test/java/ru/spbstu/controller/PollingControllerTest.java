package ru.spbstu.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.spbstu.config.PollingProperties;
import ru.spbstu.service.PollingScheduler;

@WebMvcTest(PollingController.class)
class PollingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PollingScheduler scheduler;

    @MockBean
    private PollingProperties properties;

    PollingControllerTest(PollingScheduler scheduler, PollingProperties properties) {
        this.scheduler = scheduler;
        this.properties = properties;
    }

    @Test
    void start_ShouldReturnOk() throws Exception {
        mockMvc.perform(post("/polling/start"))
                .andExpect(status().isOk())
                .andExpect(content().string("Polling started successfully"));
    }

    @Test
    void start_ShouldReturnConflict_WhenAlreadyRunning() throws Exception {
        doThrow(new IllegalStateException("Polling is already running")).when(scheduler).start(any());

        mockMvc.perform(post("/polling/start"))
                .andExpect(status().isConflict());
    }

    @Test
    void stop_ShouldReturnOk() throws Exception {
        mockMvc.perform(post("/polling/stop"))
                .andExpect(status().isOk())
                .andExpect(content().string("Polling stopped"));
    }

    @Test
    void status_ShouldReturnStatusJson() throws Exception {
        when(properties.getN()).thenReturn(2);
        when(properties.getT()).thenReturn(10);
        when(scheduler.isRunning()).thenReturn(true);
        when(scheduler.getActiveApis()).thenReturn(List.of("coingecko", "frankfurter"));

        mockMvc.perform(get("/polling/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.running").value(true))
                .andExpect(jsonPath("$.n").value(2))
                .andExpect(jsonPath("$.t").value(10))
                .andExpect(jsonPath("$.activeApis[0]").value("coingecko"));
    }
}