package com.tdb.prasadam.order;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Reports")
class ReportController {

    private final ReportService service;

    ReportController(ReportService service) {
        this.service = service;
    }

    @GetMapping("/api/v1/temples/{templeId}/reports/daily-collection")
    @Operation(
            summary = "Daily collection report",
            description = "Total amount and count per item for orders placed on the date (IST). "
                    + "Cancelled orders are left out.")
    DailyCollectionReport dailyCollection(@PathVariable long templeId, @RequestParam LocalDate date) {
        return service.dailyCollection(templeId, date);
    }
}
