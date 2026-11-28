package ru.spbstu.io;

import java.io.IOException;
import java.util.List;
import ru.spbstu.model.AggregatedData;

/** Интерфейс для записи в файл информации полученной из API. */
public interface DataWriter {
    void write(List<AggregatedData> data, String filePath, boolean append) throws IOException;
}