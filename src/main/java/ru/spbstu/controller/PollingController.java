package ru.spbstu.controller;

import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import ru.spbstu.config.PollingProperties;
import ru.spbstu.model.ApiRequestConfig;
import ru.spbstu.model.dto.polling.PollingStartRequest;
import ru.spbstu.model.dto.polling.PollingStatusResponse;
import ru.spbstu.service.PollingScheduler;

/** Контроллер для управления опросом API. */
@RestController
@RequestMapping("/polling")
public class PollingController {

    private static final Logger log = LoggerFactory.getLogger(PollingController.class);

    private final PollingScheduler scheduler;
    private final PollingProperties properties;

    public PollingController(PollingScheduler scheduler, PollingProperties properties) {
        this.scheduler = scheduler;
        this.properties = properties;
    }

    @PostMapping("/start")
    public ResponseEntity<String> start(@RequestBody(required = false) PollingStartRequest request) {
        log.info("Received request to start polling");
        List<ApiRequestConfig> configs = null;

        // Если в теле запроса переданы кастомные задачи (api + params)
        if (request != null && request.configs() != null) {
            configs = request.configs().stream()
                    .map(t -> new ApiRequestConfig(t.api(), t.params()))
                    .collect(Collectors.toList());
        }

        try {
            // Если configs == null, планировщик возьмет дефолтные задачи из application.yml
            scheduler.start(configs);
            return ResponseEntity.ok("Polling started successfully");
        } catch (IllegalStateException e) {
            // 409 Conflict: опрос уже запущен
            log.warn("Failed to start polling: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (IllegalArgumentException e) {
            // 400 Bad Request: неверные параметры
            log.warn("Invalid arguments for polling start: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PostMapping("/stop")
    public ResponseEntity<String> stop() {
        log.info("Received request to stop polling");
        scheduler.stop();
        return ResponseEntity.ok("Polling stopped");
    }

    @GetMapping("/status")
    public ResponseEntity<PollingStatusResponse> status() {
        PollingStatusResponse response = new PollingStatusResponse(
                scheduler.isRunning(),
                properties.getN(),
                properties.getT(),
                scheduler.getActiveApis()
        );
        return ResponseEntity.ok(response);
    }
}