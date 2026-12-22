package com.tdb.prasadam.order;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** One page of orders, newest first. */
record OrderPage(
        List<Summary> orders,
        @Schema(description = "Pass as cursor to get the next page; null on the last page", nullable = true)
                Long nextCursor) {

    /** An order without its lines, which keeps a page to one query. */
    record Summary(
            Long id,
            String devoteeName,
            String phone,
            String collectionCounter,
            LocalDate collectionDate,
            OrderStatus status,
            BigDecimal total,
            Instant createdAt) {

        static Summary of(PrasadamOrder order) {
            return new Summary(
                    order.getId(),
                    order.getDevoteeName(),
                    order.getPhone(),
                    order.getCollectionCounter(),
                    order.getCollectionDate(),
                    order.getStatus(),
                    order.getTotal(),
                    order.getCreatedAt());
        }
    }

    /** {@code found} holds up to one order more than the page, which tells whether there is a next page. */
    static OrderPage of(List<PrasadamOrder> found, int limit) {
        List<Summary> page = found.stream().limit(limit).map(Summary::of).toList();
        return new OrderPage(page, found.size() > limit ? page.getLast().id() : null);
    }
}
