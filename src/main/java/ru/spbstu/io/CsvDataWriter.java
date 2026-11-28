package ru.spbstu.io;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import ru.spbstu.model.AggregatedData;

/** Реализация DataWriter для записи информации от API в CSV файл. */
public class CsvDataWriter implements DataWriter {

    private static final String ARRAY_DELIMITER = "|";
    private final ObjectMapper objectMapper;

    public CsvDataWriter() {
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public void write(List<AggregatedData> data, String filePath, boolean append) throws IOException {
        if (data == null || data.isEmpty()) {
            return;
        }

        List<AggregatedData> allData = new ArrayList<>();

        if (append && Files.exists(Path.of(filePath))) {
            try {
                CsvDataReader reader = new CsvDataReader();
                allData.addAll(reader.read(filePath));
            } catch (IOException e) {
                System.err.println("Warning: Could not read existing CSV file. Overwriting.");
            }
        }

        allData.addAll(data);

        Set<String> allHeaders = new TreeSet<>();
        allHeaders.add("id");
        allHeaders.add("source");
        allHeaders.add("timestamp");

        List<Map<String, String>> flatRows = new ArrayList<>();

        for (AggregatedData item : allData) {
            Map<String, String> flatRow = new LinkedHashMap<>();
            flatRow.put("id", item.id());
            flatRow.put("source", item.source());
            flatRow.put("timestamp", item.timestamp());

            JsonNode dataNode = objectMapper.valueToTree(item.data());
            flattenJsonNode(dataNode, "data", flatRow);
            flatRows.add(flatRow);
            allHeaders.addAll(flatRow.keySet());
        }

        try (FileWriter writer = new FileWriter(filePath, false);
             CSVPrinter csvPrinter = createCsvPrinter(writer, allHeaders)) {

            for (Map<String, String> row : flatRows) {
                List<String> csvRow = new ArrayList<>();
                for (String header : allHeaders) {
                    csvRow.add(row.get(header));
                }

                csvPrinter.printRecord(csvRow);
            }
        } catch (IOException e) {
            throw new IOException("Error: when writting file: " + e.getMessage(), e);
        }
    }

    private CSVPrinter createCsvPrinter(FileWriter writer, Set<String> headers) throws IOException {
        CSVFormat format =
                CSVFormat.DEFAULT
                        .builder()
                        .setHeader(headers.toArray(new String[0]))
                        .setDelimiter(',')
                        .setQuote('"')
                        .setRecordSeparator("\n")
                        .build();

        return new CSVPrinter(writer, format);
    }

    private void flattenJsonNode(JsonNode node, String prefix, Map<String, String> result) {
        if (node == null || node.isNull()) {
            result.put(prefix, "");
            return;
        }

        if (node.isObject()) {
            node.fields()
                    .forEachRemaining(
                            entry -> flattenJsonNode(entry.getValue(), prefix + "." + entry.getKey(), result));
        } else if (node.isArray()) {
            List<String> values = new ArrayList<>();

            node.forEach(
                    n -> {
                        if (n.isObject()) {
                            Map<String, String> tempMap = new HashMap<>();
                            flattenJsonNode(n, prefix, tempMap);
                            result.putAll(tempMap);
                        } else {
                            values.add(n.asText());
                        }
                    });

            if (!values.isEmpty()) {
                result.put(prefix, String.join(ARRAY_DELIMITER, values));
            }
        } else {
            result.put(prefix, node.asText());
        }
    }
}