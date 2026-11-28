package ru.spbstu.io;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import ru.spbstu.model.AggregatedData;

/** Реализация DataReader для чтения информации от API из CSV файла. */
public class CsvDataReader implements DataReader {

    @Override
    public List<AggregatedData> read(String filePath) throws IOException {
        List<AggregatedData> result = new ArrayList<>();

        if (!Files.exists(Path.of(filePath))) {
            return result;
        }

        try (Reader reader = new FileReader(filePath);
             CSVParser csvParser =
                     new CSVParser(
                             reader,
                             CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).build())) {

            for (CSVRecord csvRecord : csvParser) {
                try {
                    String id = csvRecord.get("id");
                    String source = csvRecord.get("source");
                    String timestamp = csvRecord.get("timestamp");

                    Map<String, Object> dataMap = new LinkedHashMap<>();
                    for (String header : csvParser.getHeaderNames()) {
                        if (header.startsWith("data.")) {
                            String key = header.substring(5);
                            String value = csvRecord.get(header);
                            if (value != null && !value.isEmpty()) {
                                dataMap.put(key, value);
                            }
                        }
                    }

                    result.add(new AggregatedData(id, source, timestamp, dataMap));
                } catch (IllegalArgumentException e) {
                    System.err.println("Warning: skipping row in CSV.");
                }
            }
        } catch (IOException e) {
            throw new IOException("Error: when reading file: " + e.getMessage(), e);
        }

        return result;
    }
}