package ru.spbstu.io;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ru.spbstu.model.AggregatedData;

/** Параллельная запись в файл с потокобезопасностью. */
@Component
public class ParallelDataWriter {

    private static final Logger log = LoggerFactory.getLogger(ParallelDataWriter.class);
    private static final AggregatedData POISON_PILL = new AggregatedData("POISON", "PILL", "0", null);

    private final DataWriter writer;

    @Value("${app.polling.file-path}")
    private String filePath;

    @Value("${app.polling.append}")
    private boolean append;

    private final BlockingQueue<AggregatedData> queue = new LinkedBlockingQueue<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public ParallelDataWriter(DataWriter writer) {
        this.writer = writer;
    }

    /** Запускается автоматически при старте Spring. */
    @PostConstruct
    public void start() {
        executor.submit(() -> {
            try {
                while (true) {
                    AggregatedData firstElement = queue.take();
                    if (firstElement == POISON_PILL) {
                        break;
                    }
                    List<AggregatedData> dataList = new ArrayList<>();
                    dataList.add(firstElement);
                    queue.drainTo(dataList);

                    boolean poisonPillFound = dataList.remove(POISON_PILL);
                    writeBatch(dataList);

                    if (poisonPillFound) {
                        break;
                    }
                }
            } catch (InterruptedException intE) {
                Thread.currentThread().interrupt();
                log.warn("Writer thread interrupted.");
                flushQueue();
            }
        });
    }

    /** Добавляет данные в очередь на запись. */
    public void enqueue(AggregatedData data) {
        try {
            queue.put(data);
        } catch (InterruptedException intE) {
            Thread.currentThread().interrupt();
            log.error("Failed to add data to write queue", intE);
        }
    }

    /** Останавливает пул потоков при выключении Spring. */
    @PreDestroy
    public void stop() {
        try {
            queue.put(POISON_PILL);
        } catch (InterruptedException intE) {
            Thread.currentThread().interrupt();
        }
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException intE) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private void writeBatch(List<AggregatedData> dataList) {
        if (dataList.isEmpty()) return;
        try {
            writer.write(dataList, filePath, append);
            append = true; // После первой записи всегда дозаписываем
        } catch (IOException ioE) {
            log.error("Failed to write to file {}: {}", filePath, ioE.getMessage());
        }
    }

    private void flushQueue() {
        List<AggregatedData> lastBatch = new ArrayList<>();
        queue.drainTo(lastBatch);
        lastBatch.remove(POISON_PILL);
        if (!lastBatch.isEmpty()) {
            try {
                writer.write(lastBatch, filePath, append);
            } catch (IOException ioE) {
                log.error("Failed to flush remaining data to file: {}", ioE.getMessage());
            }
        }
    }
}