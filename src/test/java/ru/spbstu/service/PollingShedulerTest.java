package ru.spbstu.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.spbstu.config.PollingProperties;
import ru.spbstu.io.ParallelDataWriter;

class PollingSchedulerTest {

    private PollingScheduler scheduler;

    @BeforeEach
    void setUp() {
        DataAggregatorService aggregatorService = mock(DataAggregatorService.class);
        ParallelDataWriter parallelDataWriter = mock(ParallelDataWriter.class);

        PollingProperties properties = new PollingProperties();
        properties.setN(2);
        properties.setT(1); // 1 секунда для теста

        PollingProperties.TaskConfig task = new PollingProperties.TaskConfig();
        task.setApi("testApi");
        task.setParams(Map.of());
        properties.setTasks(List.of(task));

        scheduler = new PollingScheduler(aggregatorService, parallelDataWriter, properties);
    }

    @Test
    void startAndStop_ShouldChangeStatus() {
        assertFalse(scheduler.isRunning());

        scheduler.start(null, null, null); // null означает взять задачи из properties
        assertTrue(scheduler.isRunning());
        assertTrue(scheduler.getActiveApis().contains("testApi"));

        scheduler.stop();
        assertFalse(scheduler.isRunning());
        assertTrue(scheduler.getActiveApis().isEmpty());
    }

    @Test
    void start_ShouldThrowException_WhenAlreadyRunning() {
        scheduler.start(null, null, null);
        assertThrows(IllegalStateException.class, () -> scheduler.start(null, null, null));
    }
}