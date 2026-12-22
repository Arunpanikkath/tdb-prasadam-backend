package com.tdb.prasadam.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

record OrderResponse(
        Long id,
        Long templeId,
        String devoteeName,
        String phone,
        String collectionCounter,
        LocalDate collectionDate,
        OrderStatus status,
        BigDecimal total,
        Instant createdAt,
        Instant cancelledAt,
        List<Line> items) {

    record Line(Long itemId, String name, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {}

    static OrderResponse of(PrasadamOrder order) {
        List<Line> lines = order.getLines().stream()
                .map(line -> new Line(
                        line.getItem().getId(),
                        line.getItem().getName(),
                        line.getQuantity(),
                        line.getUnitPrice(),
                        line.lineTotal()))
                .toList();
        return new OrderResponse(
                order.getId(),
                order.getTempleId(),
                order.getDevoteeName(),
                order.getPhone(),
                order.getCollectionCounter(),
                order.getCollectionDate(),
                order.getStatus(),
                order.getTotal(),
                order.getCreatedAt(),
                order.getCancelledAt(),
                lines);
    }
}
