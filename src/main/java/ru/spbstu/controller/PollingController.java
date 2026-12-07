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

    public PollingController(PollingScheduler scheduler) {
        this.scheduler = scheduler;
    }

    @PostMapping("/start")
    public ResponseEntity<String> start(@RequestBody(required = false) PollingStartRequest request) {
        log.info("Received request to start polling");

        Integer n = (request != null) ? request.n() : null;
        Integer t = (request != null) ? request.t() : null;
        List<ApiRequestConfig> configs = null;

        if (request != null && request.configs() != null) {
            configs = request.configs().stream()
                    .map(task -> new ApiRequestConfig(task.api(), task.params()))
                    .collect(Collectors.toList());
        }

        try {
            scheduler.start(n, t, configs);
            return ResponseEntity.ok("Polling started successfully");
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (IllegalArgumentException e) {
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
                scheduler.getCurrentN(),
                scheduler.getCurrentT(),
                scheduler.getActiveApis()
        );
        return ResponseEntity.ok(response);
    }
}