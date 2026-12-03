package ru.spbstu.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import ru.spbstu.model.AggregatedData;

class CsvIoTest {
    private final String testFile = "test_io.csv";

    @AfterEach
    void tearDown() {
        try {
            Files.deleteIfExists(Path.of(testFile));
        } catch (IOException e) {
            System.err.println("Failed to delete test file: " + e.getMessage());
        }
    }

    @Test
    void testWriteAndReadCsv_WithNestedData() {
        CsvDataWriter writer = new CsvDataWriter();
        CsvDataReader reader = new CsvDataReader();

        // Сощдание данных с вложенностью и массивом, проверка flattenJsonNode
        Map<String, Object> nestedData = Map.of(
                "nestedObj", Map.of("key1", "val1", "key2", "val2"),
                "nestedArray", List.of("a", "b", "c")
        );
        AggregatedData data = new AggregatedData("1", "test", "time", nestedData);

        try {
            // Запись (новый файл)
            writer.write(List.of(data), testFile, false);
            assertTrue(Files.exists(Path.of(testFile)));

            // Чтение
            List<AggregatedData> readData = reader.read(testFile);
            assertEquals(1, readData.size());
            assertEquals("1", readData.getFirst().id());

            // Проверка записи данных
            Map<?, ?> readMap = (Map<?, ?>) readData.getFirst().data();
            assertTrue(readMap.containsKey("nestedObj.key1"));
            assertEquals("val1", readMap.get("nestedObj.key1"));
            assertEquals("a|b|c", readMap.get("nestedArray"));

            // Проверяем режим дозаписи (append)
            writer.write(List.of(data), testFile, true);
            List<AggregatedData> appendedData = reader.read(testFile);
            assertEquals(2, appendedData.size()); // Должно быть 2 записи

        } catch (IOException e) {
            fail("Test failed due to IOException: " + e.getMessage());
        }
    }

    @Test
    void read_ShouldReturnEmptyList_WhenFileDoesNotExist() {
        CsvDataReader reader = new CsvDataReader();
        try {
            List<AggregatedData> result = reader.read("non_existent_file.csv");
            assertTrue(result.isEmpty());
        } catch (IOException e) {
            fail("Should not throw exception on missing file: " + e.getMessage());
        }
    }
}