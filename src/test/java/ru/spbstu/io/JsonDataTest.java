package ru.spbstu.io;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.spbstu.model.AggregatedData;

class JsonDataTest {
    @TempDir Path tempDir;

    @Test
    void testWriteAndReadJson() {
        JsonDataWriter writer = new JsonDataWriter();
        JsonDataReader reader = new JsonDataReader();

        File tempFile = tempDir.resolve("test.json").toFile();
        String filePath = tempFile.getAbsolutePath();

        AggregatedData data1 = new AggregatedData("id1", "api1", "time", "data1");
        AggregatedData data2 = new AggregatedData("id2", "api2", "time", "data2");

        try {
            writer.write(List.of(data1), filePath, false);// создание
            writer.write(List.of(data2), filePath, true); // append

            List<AggregatedData> result = reader.read(filePath);
            Assertions.assertEquals(2, result.size());
            Assertions.assertEquals("id1", result.getFirst().id());
            Assertions.assertEquals("api2", result.getLast().source());
        } catch (IOException e) {
            Assertions.fail("Ошибка IO: " + e.getMessage());
        }
    }
}