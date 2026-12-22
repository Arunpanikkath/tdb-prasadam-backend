package com.tdb.prasadam.order;

import com.tdb.prasadam.common.ApiException;
import com.tdb.prasadam.common.BusinessTime;
import com.tdb.prasadam.temple.TempleRepository;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ReportService {

    private final OrderRepository orders;
    private final TempleRepository temples;
    private final BusinessTime time;

    ReportService(OrderRepository orders, TempleRepository temples, BusinessTime time) {
        this.orders = orders;
        this.temples = temples;
        this.time = time;
    }

    /** Counts orders by the IST day they were placed and paid for, not the day they are collected. */
    @Transactional(readOnly = true)
    DailyCollectionReport dailyCollection(long templeId, LocalDate date) {
        temples.requireExists(templeId);
        if (date.isAfter(time.today())) {
            throw ApiException.invalid("date", "must be today or earlier");
        }
        return DailyCollectionReport.of(
                templeId,
                date,
                orders.totalsPerItem(templeId, time.startOfDay(date), time.startOfDay(date.plusDays(1))));
    }
}
