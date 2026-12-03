package ru.spbstu.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import ru.spbstu.model.AggregatedData;

class JsonIoTest {
    private final String testFile = "test_io.json";

    @AfterEach
    void tearDown() {
        try {
            Files.deleteIfExists(Path.of(testFile));
        } catch (IOException e) {
            System.err.println("Не удалось удалить тестовый файл: " + e.getMessage());
        }
    }

    @Test
    void testWriteAndRead() {
        JsonDataWriter writer = new JsonDataWriter();
        JsonDataReader reader = new JsonDataReader();

        AggregatedData data = new AggregatedData("1", "test", "time", "some_data");

        try {
            // Проверка записи
            writer.write(List.of(data), testFile, false);
            assertTrue(Files.exists(Path.of(testFile)));

            // Проверка чтения
            List<AggregatedData> readData = reader.read(testFile);
            assertEquals(1, readData.size());

            assertEquals("1", readData.getFirst().id());
            assertEquals("test", readData.getFirst().source());
        } catch (IOException e) {
            fail("Error input/output: " + e.getMessage());
        }
    }
}