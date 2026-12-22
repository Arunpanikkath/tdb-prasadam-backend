package com.tdb.prasadam.order;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Money taken by a temple on one day. The total is added up from the items, so the two always agree. */
record DailyCollectionReport(Long templeId, LocalDate date, BigDecimal total, List<ItemTotal> items) {

    static DailyCollectionReport of(long templeId, LocalDate date, List<ItemTotal> items) {
        BigDecimal total = items.stream().map(ItemTotal::amount).reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
        return new DailyCollectionReport(templeId, date, total, items);
    }
}
