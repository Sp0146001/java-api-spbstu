package ru.spbstu.service;

import jakarta.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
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

/** Планировщик, управляющий потоками опроса API. */
@Service
public class PollingScheduler {

    private static final Logger log = LoggerFactory.getLogger(PollingScheduler.class);

    private final DataAggregatorService aggregatorService;
    private final ParallelDataWriter parallelDataWriter;
    private final PollingProperties properties;

    private ScheduledThreadPoolExecutor executor;
    private final List<Future<?>> activeFutures = new ArrayList<>();
    private final AtomicBoolean isRunning = new AtomicBoolean(false);
    private final List<String> activeApis = new ArrayList<>();

    // Время последнего ЗАВЕРШЕНИЯ задачи
    private final ConcurrentHashMap<ApiRequestConfig, Long> lastExecutionTimes = new ConcurrentHashMap<>();
    // Задачи, которые ПРЯМО СЕЙЧАС выполняются
    private final Set<ApiRequestConfig> runningTasks = ConcurrentHashMap.newKeySet();

    private int currentN;
    private int currentT;

    public PollingScheduler(DataAggregatorService aggregatorService,
                            ParallelDataWriter parallelDataWriter,
                            PollingProperties properties) {
        this.aggregatorService = aggregatorService;
        this.parallelDataWriter = parallelDataWriter;
        this.properties = properties;
        this.currentN = properties.getN();
        this.currentT = properties.getT();
    }

    public synchronized void start(Integer customN, Integer customT, List<ApiRequestConfig> customTasks) {
        if (isRunning.get()) {
            throw new IllegalStateException("Polling is already running");
        }

        int threads = (customN != null && customN > 0) ? customN : properties.getN();
        int interval = (customT != null && customT > 0) ? customT : properties.getT();

        this.currentN = threads;
        this.currentT = interval;

        List<ApiRequestConfig> tasksToRun = customTasks;
        if (tasksToRun == null || tasksToRun.isEmpty()) {
            tasksToRun = new ArrayList<>();
            for (var task : properties.getTasks()) {
                tasksToRun.add(new ApiRequestConfig(task.getApi(), task.getParams()));
            }
        }

        isRunning.set(true);
        activeApis.clear();
        lastExecutionTimes.clear();
        runningTasks.clear();
        executor = new ScheduledThreadPoolExecutor(threads);

        log.info("Starting polling. Threads: {}, Interval: {}s, Tasks: {}", threads, interval, tasksToRun.size());

        for (ApiRequestConfig config : tasksToRun) {
            activeApis.add(config.apiName());
            Runnable task = createPollingTask(config, interval);
            Future<?> future = executor.scheduleWithFixedDelay(task, 0, interval, TimeUnit.SECONDS);
            activeFutures.add(future);
        }
    }

    private Runnable createPollingTask(ApiRequestConfig config, int interval) {
        return () -> {
            long now = System.currentTimeMillis();
            Long lastFinish = lastExecutionTimes.get(config);

            if (lastFinish != null && (now - lastFinish) < (interval * 1000L)) {
                log.info("Skipping duplicate task for {} - t={}s has not passed since last finish", config.apiName(), interval);
                return;
            }

            if (!runningTasks.add(config)) {
                log.info("Skipping duplicate task for {} - identical task is already running", config.apiName());
                return;
            }

            try {
                AggregatedData data = aggregatorService.aggregateFromApi(config);
                if (data != null) {
                    parallelDataWriter.enqueue(data);
                }
            } catch (Exception e) {
                log.error("Polling failed for {}: {}", config.apiName(), e.getMessage());
            } finally {
                runningTasks.remove(config);
                lastExecutionTimes.put(config, System.currentTimeMillis());
            }
        };
    }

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
        activeApis.clear();
        log.info("Polling stopped.");
    }

    public boolean isRunning() {
        return isRunning.get();
    }

    public List<String> getActiveApis() {
        return activeApis;
    }

    public int getCurrentN() {
        return currentN;
    }

    public int getCurrentT() {
        return currentT;
    }

    @PreDestroy
    public void onDestroy() {
        stop();
    }
}