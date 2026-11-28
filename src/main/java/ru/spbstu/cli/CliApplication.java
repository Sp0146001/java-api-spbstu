package ru.spbstu.cli;

import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.spbstu.config.AppFactory;
import ru.spbstu.io.DataReader;
import ru.spbstu.io.DataWriter;
import ru.spbstu.model.AggregatedData;
import ru.spbstu.model.ApiRequestConfig;
import ru.spbstu.service.DataAggregatorService;

/** CLI-слой. Не содержит логики агрегации и HTTP-запросов. */
public class CliApplication {

    private static final Logger log = LoggerFactory.getLogger(CliApplication.class);

    private final AppFactory factory;
    private final PrintStream out;
    private final PrintStream err;

    public CliApplication(AppFactory factory, PrintStream out, PrintStream err) {
        this.factory = factory;
        this.out = out;
        this.err = err;
    }

    public void run(String[] args) {
        if (args.length == 0) {
            printUsage();
            return;
        }

        try {
            switch (args[0]) {
                case "fetch" -> runFetch(args);
                case "read" -> runRead(args);
                default -> {
                    err.println("Error: unknown command: " + args[0]);
                    printUsage();
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            log.error("Critical error in CLI application: {}", e.getMessage(), e);
            err.println("Error: " + e.getMessage());
        }
    }

    private void runFetch(String[] args) throws IOException {
        if (args.length < 4) {
            err.println("Usage: fetch <api1,api2,...|all> <csv|json> <create|append> [file]");
            return;
        }

        DataAggregatorService service = factory.createAggregatorService();

        List<String> selectedApis = new ArrayList<>();
        for (String rawApi : args[1].split(",")) {
            String api = rawApi.trim();
            if (api.equals("all")) {
                selectedApis.addAll(service.getAvailableApis());
            } else if (service.hasApi(api)) {
                selectedApis.add(api);
            } else {
                err.println("Error: API '" + api + "' not found!");
                return;
            }
        }

        String format = args[2].toLowerCase(Locale.ROOT);
        if (!format.equals("csv") && !format.equals("json")) {
            err.println("Error: unsupported format: " + args[2]);
            return;
        }

        boolean append;
        if (args[3].equalsIgnoreCase("append")) {
            append = true;
        } else if (args[3].equalsIgnoreCase("create")) {
            append = false;
        } else {
            err.println("Error: mode must be create or append");
            return;
        }

        String filePath = args.length >= 5 ? args[4] : "data." + format;

        List<ApiRequestConfig> configs = new ArrayList<>();
        for (String api : selectedApis) {
            configs.add(new ApiRequestConfig(api, new HashMap<>()));
        }

        List<AggregatedData> data = service.aggregateFromApis(configs);

        DataWriter writer = factory.createWriter(format);
        writer.write(data, filePath, append);

        log.info("Saved {} records to {}", data.size(), filePath);
        out.println("Saved " + data.size() + " records to " + filePath);
    }

    private void runRead(String[] args) throws IOException {
        if (args.length < 2) {
            err.println("Usage: read <file> [source]");
            return;
        }

        String filePath = args[1];
        String source = args.length >= 3 ? args[2] : null;

        DataReader reader = factory.createReader(filePath);
        List<AggregatedData> data = reader.read(filePath);

        for (AggregatedData item : data) {
            if (source == null || source.isEmpty() || item.source().equals(source)) {
                out.println(item);
            }
        }
    }

    private void printUsage() {
        out.println("Usage:");
        out.println("  fetch <api1,api2,...|all> <csv|json> <create|append> [file]");
        out.println("  read <file> [source]");
        out.println();
        out.println("Examples:");
        out.println("  fetch openmeteo,coingecko,newsapi json create data.json");
        out.println("  fetch all csv append data.csv");
        out.println("  read data.json openmeteo");
    }
}