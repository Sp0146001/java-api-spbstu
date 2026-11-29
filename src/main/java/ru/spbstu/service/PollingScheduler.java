package ru.spbstu.service;

import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.spbstu.config.PollingProperties;
import ru.spbstu.io.ParallelDataWriter;
import ru.spbstu.model.AggregatedData;
import ru.spbstu.model.ApiRequestConfig;

/** Компонент-планировщик, управляющий потоками опроса API. */
@Service
public class PollingScheduler {

    private static final Logger log = LoggerFactory.getLogger(PollingScheduler.class);

    private final DataAggregatorService aggregatorService;
    private final ParallelDataWriter parallelDataWriter;
    private final PollingProperties properties;

    private ScheduledThreadPoolExecutor executor;
    private final List<Future<?>> activeFutures = new ArrayList<>();
    private final AtomicBoolean isRunning = new AtomicBoolean(false);

    public PollingScheduler(DataAggregatorService aggregatorService,
                            ParallelDataWriter parallelDataWriter,
                            PollingProperties properties) {
        this.aggregatorService = aggregatorService;
        this.parallelDataWriter = parallelDataWriter;
        this.properties = properties;
    }

    /**
     * Запуск опроса.
     * @param customTasks (опционально) список задач, если передан через REST, заменяет YAML.
     */
    public synchronized void start(List<ApiRequestConfig> customTasks) {
        if (isRunning.get()) {
            throw new IllegalStateException("Polling is already running");
        }

        List<ApiRequestConfig> tasksToRun = customTasks;
        if (tasksToRun == null || tasksToRun.isEmpty()) {
            // Берем из YAML, если из REST ничего не пришло
            tasksToRun = new ArrayList<>();
            for (var task : properties.getTasks()) {
                tasksToRun.add(new ApiRequestConfig(task.getApi(), task.getParams()));
            }
        }

        isRunning.set(true);
        executor = new ScheduledThreadPoolExecutor(properties.getN());
        log.info("Starting polling. Threads: {}, Interval: {}s, Tasks: {}", properties.getN(), properties.getT(), tasksToRun.size());

        for (ApiRequestConfig config : tasksToRun) {
            Runnable task = createPollingTask(config);
            // scheduleWithFixedDelay гарантирует, что t секунд пройдут ПОСЛЕ окончания предыдущего запроса
            Future<?> future = executor.scheduleWithFixedDelay(task, 0, properties.getT(), TimeUnit.SECONDS);
            activeFutures.add(future);
        }
    }

    /**
     * Создание задачи (Runnable) для конкретного API.
     */
    private Runnable createPollingTask(ApiRequestConfig config) {
        return () -> {
            try {
                AggregatedData data = aggregatorService.aggregateFromApi(config);
                parallelDataWriter.enqueue(data);
            } catch (IOException | IllegalArgumentException e) {
                log.error("Polling failed for {}: {}", config.apiName(), e.getMessage());
            }
        };
    }

    /** Остановка опроса. */
    public synchronized void stop() {
        if (!isRunning.get()) {
            return;
        }

        log.info("Stopping polling...");
        for (Future<?> future : activeFutures) {
            future.cancel(true);
        }
        activeFutures.clear();

        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        isRunning.set(false);
        log.info("Polling stopped.");
    }

    public boolean isRunning() {
        return isRunning.get();
    }

    @PreDestroy
    public void onDestroy() {
        stop();
        log.info("Scheduler destroyed.");
    }
}