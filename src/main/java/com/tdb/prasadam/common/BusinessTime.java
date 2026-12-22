package com.tdb.prasadam.common;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Component;

/** The only place that reads the clock. Instants are stored in UTC; days are counted in Indian Standard Time. */
@Component
public class BusinessTime {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    private final Clock clock;

    BusinessTime(Clock clock) {
        this.clock = clock;
    }

    /** Microseconds, because that is what the database keeps. */
    public Instant now() {
        return clock.instant().truncatedTo(ChronoUnit.MICROS);
    }

    public LocalDate today() {
        return LocalDate.ofInstant(clock.instant(), IST);
    }

    public Instant startOfDay(LocalDate date) {
        return date.atStartOfDay(IST).toInstant();
    }
}
