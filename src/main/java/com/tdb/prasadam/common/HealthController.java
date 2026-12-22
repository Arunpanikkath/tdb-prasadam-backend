package com.tdb.prasadam.common;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Health")
class HealthController {

    @GetMapping("/health")
    @Operation(summary = "Check that the service is up")
    Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
