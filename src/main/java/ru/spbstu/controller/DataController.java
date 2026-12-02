package ru.spbstu.controller;

import java.io.IOException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import ru.spbstu.io.DataReader;
import ru.spbstu.model.AggregatedData;

/** Контроллер для чтения сохраненных данных из файла. */
@RestController
@RequestMapping("/data")
public class DataController {

    private static final Logger log = LoggerFactory.getLogger(DataController.class);

    private final DataReader dataReader;
    private final String filePath;

    // Spring внедрит DataReader (JSON или CSV) и путь к файлу из application.yml
    public DataController(DataReader dataReader, @Value("${app.polling.file-path}") String filePath) {
        this.dataReader = dataReader;
        this.filePath = filePath;
    }

    /**
     * Получить содержимое файла с результатами.
     * @param source (опционально) фильтр по источнику (например, coingecko)
     * @return список агрегированных данных
     */
    @GetMapping
    public List<AggregatedData> getData(@RequestParam(required = false) String source) {
        log.info("Received request to read data from file: {}, source filter: {}", filePath, source);

        try {
            List<AggregatedData> allData = dataReader.read(filePath);

            // Если передан source, фильтруем список
            if (source != null && !source.trim().isEmpty()) {
                return allData.stream()
                        .filter(item -> item.source().equalsIgnoreCase(source.trim()))
                        .toList();
            }

            return allData;
        } catch (IOException e) {
            // 500 - Internal Server Error.
            log.error("Failed to read data from file {}", filePath, e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error reading data file", e);
        }
    }
}