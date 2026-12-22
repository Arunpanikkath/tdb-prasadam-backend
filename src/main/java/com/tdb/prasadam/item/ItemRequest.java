package com.tdb.prasadam.item;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** The full state of an item. Used to create one and to replace one, so every field must be stated. */
record ItemRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull @DecimalMin("0.01") @Digits(integer = 6, fraction = 2) BigDecimal price,
        @NotNull Boolean active,
        @Schema(description = "Most that can be ordered per collection date. Null or left out means no limit.") @Min(1)
                Integer dailyLimit) {}
