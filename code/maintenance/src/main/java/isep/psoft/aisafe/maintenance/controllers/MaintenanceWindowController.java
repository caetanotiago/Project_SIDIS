package isep.psoft.aisafe.maintenance.controllers;

import io.swagger.v3.oas.annotations.Operation;
import isep.psoft.aisafe.maintenance.dto.MaintenanceWindowDTO;
import isep.psoft.aisafe.maintenance.query.MaintenanceWindowService;
import isep.psoft.aisafe.maintenance.saga.SagaCommandLogDTO;
import isep.psoft.aisafe.maintenance.saga.SagaCommandLogRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v3")
@RequiredArgsConstructor
public class MaintenanceWindowController {

    private final MaintenanceWindowService windows;
    private final SagaCommandLogRepository commandLog;

    @GetMapping("/maintenance-windows/{registration}")
    @Operation(summary = "SFO step T3a as a query: ongoing or due maintenance of an aircraft within a time window")
    public ResponseEntity<MaintenanceWindowDTO> window(
            @PathVariable String registration,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return ResponseEntity.ok(windows.verify(registration, from, to));
    }

    @GetMapping("/saga-commands/{commandId}")
    @Operation(summary = "Saga commands received by this replica (idempotency log): processed once, deliveries counted")
    public ResponseEntity<SagaCommandLogDTO> command(@PathVariable String commandId) {
        return commandLog.findById(commandId)
                .map(SagaCommandLogDTO::from)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new EntityNotFoundException("Saga command " + commandId
                        + " was not received by this replica."));
    }

    @GetMapping("/saga-commands")
    @Operation(summary = "Saga commands of one saga received by this replica")
    public ResponseEntity<List<SagaCommandLogDTO>> commands(@RequestParam String sagaId) {
        return ResponseEntity.ok(commandLog.findBySagaIdOrderByFirstReceivedAtAsc(sagaId).stream()
                .map(SagaCommandLogDTO::from)
                .toList());
    }
}
