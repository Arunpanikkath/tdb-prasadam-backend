package com.tdb.prasadam.temple;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Temples")
class TempleController {

    private final TempleRepository temples;

    TempleController(TempleRepository temples) {
        this.temples = temples;
    }

    @GetMapping("/api/v1/temples")
    @Operation(summary = "List temples")
    List<Temple> list() {
        return temples.findAll(Sort.by("id"));
    }
}
