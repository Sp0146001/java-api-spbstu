package ru.spbstu.io;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.spbstu.model.AggregatedData;

class CsvDataTest {
    @TempDir
    Path tempDir;

    @Test
    void testWriteAndReadCsv() {
        CsvDataWriter writer = new CsvDataWriter();
        CsvDataReader reader = new CsvDataReader();

        File tempFile = tempDir.resolve("test.csv").toFile();
        String filePath = tempFile.getAbsolutePath();

        AggregatedData data1 = new AggregatedData("id1", "api1", "time", Map.of("msg", "hello"));

        try {
            writer.write(List.of(data1), filePath, false);
            List<AggregatedData> result = reader.read(filePath);
            Assertions.assertEquals(1, result.size());
            Assertions.assertEquals("hello", ((Map<?, ?>) result.getFirst().data()).get("msg"));
        } catch (IOException e) {
            Assertions.fail("Ошибка IO: " + e.getMessage());
        }
    }
}