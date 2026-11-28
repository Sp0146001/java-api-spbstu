package ru.spbstu.io;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import ru.spbstu.model.AggregatedData;

/** Реализация DataWriter для записи информации от API в JSON файл. */
public class JsonDataWriter implements DataWriter {

    private final ObjectMapper objectMapper;

    public JsonDataWriter() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public void write(List<AggregatedData> data, String filePath, boolean append) throws IOException {
        File file = new File(filePath);
        List<AggregatedData> existingData = new ArrayList<>();

        if (append && file.exists()) {
            try {
                String content = Files.readString(Path.of(filePath));
                if (!content.isEmpty()) {
                    AggregatedData[] loadedData = objectMapper.readValue(content, AggregatedData[].class);
                    if (loadedData != null) {
                        existingData = new ArrayList<>(List.of(loadedData));
                    }
                }
            } catch (IOException e) {
                System.err.println("Warning: Could not read existing JSON file. Overwritting");
            }
        }

        existingData.addAll(data);
        objectMapper.writeValue(file, existingData);
    }
}