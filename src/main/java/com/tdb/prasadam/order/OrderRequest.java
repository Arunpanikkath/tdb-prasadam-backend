package com.tdb.prasadam.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

/** Carries no prices: the server looks them up. */
record OrderRequest(
        @NotBlank @Size(max = 100) String devoteeName,
        @NotNull @Pattern(regexp = PhoneNumber.PATTERN, message = PhoneNumber.MESSAGE) String phone,
        @NotBlank @Size(max = 50) String collectionCounter,
        @NotNull LocalDate collectionDate,
        @NotEmpty @Size(max = 50) List<@NotNull @Valid Line> items) {

    record Line(@NotNull Long itemId, @NotNull @Min(1) @Max(1000) Integer quantity) {}
}
