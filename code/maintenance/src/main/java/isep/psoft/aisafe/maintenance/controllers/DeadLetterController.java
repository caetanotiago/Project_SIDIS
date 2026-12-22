package isep.psoft.aisafe.maintenance.controllers;

import io.swagger.v3.oas.annotations.Operation;
import isep.psoft.aisafe.infrastructure.messaging.DeadLetterService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v3/admin/dead-letters")
@ConditionalOnProperty(prefix = "aisafe.messaging", name = "enabled", havingValue = "true")
@RequiredArgsConstructor
public class DeadLetterController {

    private final DeadLetterService deadLetters;

    @GetMapping
    @Operation(summary = "Dead-letter queues of this replica and how many messages each one holds")
    public ResponseEntity<List<DeadLetterService.DeadLetterQueue>> inspect() {
        return ResponseEntity.ok(deadLetters.inspect());
    }

    @PostMapping("/{queue}/reprocess")
    @Operation(summary = "Move up to max messages from <queue>.dlq back to <queue> (after the cause was fixed)")
    public ResponseEntity<DeadLetterService.Reprocessed> reprocess(@PathVariable String queue,
                                                                   @RequestParam(defaultValue = "100") int max) {
        return ResponseEntity.ok(deadLetters.reprocess(queue, max));
    }
}
