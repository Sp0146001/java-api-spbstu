package ru.spbstu.io;

import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import ru.spbstu.model.AggregatedData;

class ParallelDataWriterTest {

    private DataWriter mockWriter;
    private ParallelDataWriter parallelDataWriter;

    @BeforeEach
    void setUp() {
        mockWriter = mock(DataWriter.class);
        parallelDataWriter = new ParallelDataWriter(mockWriter);
        // Внедряем значения, которые приходят из application.yml
        ReflectionTestUtils.setField(parallelDataWriter, "filePath", "test.json");
        ReflectionTestUtils.setField(parallelDataWriter, "append", false);
        parallelDataWriter.start();
    }

    @AfterEach
    void tearDown() {
        parallelDataWriter.stop();
    }

    @Test
    void enqueue_ShouldWriteDataToFile() {
        AggregatedData data = new AggregatedData("1", "test", "time", "{}");

        parallelDataWriter.enqueue(data);

        // Ждем до 3 секунд, пока мок-объект не будет вызван
        await().atMost(3, TimeUnit.SECONDS).untilAsserted(() ->
                verify(mockWriter, times(1)).write(anyList(), eq("test.json"), eq(false))
        );
    }
}