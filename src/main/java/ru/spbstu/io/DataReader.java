package ru.spbstu.io;

import java.io.IOException;
import java.util.List;
import ru.spbstu.model.AggregatedData;

/** Интерфейс для считывания из файла ранее записанной информации из от API. */
public interface DataReader {
    List<AggregatedData> read(String filePath) throws IOException;
}