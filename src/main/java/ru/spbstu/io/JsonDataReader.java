package ru.spbstu.io;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import ru.spbstu.model.AggregatedData;

/** Реализация DataReader для чтения информации от API из JSON файла. */
public class JsonDataReader implements DataReader {

    private final ObjectMapper objectMapper;

    public JsonDataReader() {
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public List<AggregatedData> read(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }

        try {
            AggregatedData[] data = objectMapper.readValue(file, AggregatedData[].class);
            return new ArrayList<>(Arrays.asList(data));
        } catch (IOException e) {
            throw new IOException("Error: when read data in JsonReader: " + e.getMessage(), e);
        }
    }
}