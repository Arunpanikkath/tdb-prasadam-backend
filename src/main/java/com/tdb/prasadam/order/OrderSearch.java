package com.tdb.prasadam.order;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

/** Query parameters of the order list. Filters are optional and combine with AND. */
record OrderSearch(
        LocalDate collectionDate,
        OrderStatus status,
        @Pattern(regexp = PhoneNumber.PATTERN, message = PhoneNumber.MESSAGE) String phone,
        @Parameter(description = "nextCursor of the previous page; leave out for page 1") @Min(1) Long cursor,
        @Parameter(description = "Page size, 20 if left out") @Min(1) @Max(100) Integer limit) {

    private static final int DEFAULT_LIMIT = 20;

    /** An unescaped + in a URL arrives as a space, so "+91..." would otherwise be refused. */
    OrderSearch {
        phone = phone == null ? null : phone.strip();
    }

    int limitOrDefault() {
        return limit == null ? DEFAULT_LIMIT : limit;
    }

    /** Only the filters that were given reach the SQL, so the database can match each search to its index. */
    Specification<PrasadamOrder> in(long templeId) {
        return (order, query, cb) -> {
            List<Predicate> filters = new ArrayList<>();
            filters.add(cb.equal(order.get("templeId"), templeId));
            if (collectionDate != null) {
                filters.add(cb.equal(order.get("collectionDate"), collectionDate));
            }
            if (status != null) {
                filters.add(cb.equal(order.get("status"), status));
            }
            if (phone != null) {
                filters.add(cb.equal(order.get("phone"), PhoneNumber.normalise(phone)));
            }
            if (cursor != null) {
                filters.add(cb.lessThan(order.get("id"), cursor));
            }
            return cb.and(filters.toArray(Predicate[]::new));
        };
    }
}
