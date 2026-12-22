package com.tdb.prasadam;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Asks the database how it would run each common search. */
class OrderSearchPlanTest extends ApiTest {

    @BeforeEach
    void insertManyOrders() {
        jdbc.update(
                """
                INSERT INTO prasadam_order (temple_id, devotee_name, phone, collection_counter, collection_date,
                                            status, total, created_at)
                SELECT 1 + MOD(x, 2), 'Devotee', CAST(9000000000 + MOD(x, 1000) AS VARCHAR), 'Pamba',
                       DATEADD(DAY, MOD(x, 60), DATE '2026-12-22'),
                       CASE WHEN MOD(x, 20) = 0 THEN 'CANCELLED' ELSE 'PLACED' END, 100, CURRENT_TIMESTAMP
                FROM SYSTEM_RANGE(1, 5000)""");
        jdbc.execute("ANALYZE");
    }

    @ParameterizedTest
    @CsvSource(
            delimiter = '|',
            textBlock =
                    """
            phone = '9000000001'                                   | IX_ORDER_TEMPLE_PHONE
            collection_date = '2026-12-24'                         | IX_ORDER_TEMPLE_DATE
            collection_date = '2026-12-24' AND status = 'CANCELLED' | IX_ORDER_TEMPLE_DATE_STATUS
            status = 'CANCELLED'                                   | IX_ORDER_TEMPLE_STATUS
            phone = '9000000001' AND id < 4000                     | IX_ORDER_TEMPLE_PHONE
            """)
    void common_search_uses_its_index(String filter, String index) {
        String plan = jdbc.queryForObject(
                "EXPLAIN SELECT * FROM prasadam_order WHERE temple_id = 1 AND " + filter
                        + " ORDER BY id DESC FETCH FIRST 21 ROWS ONLY",
                String.class);

        assertThat(plan).contains("PUBLIC." + index + ":").doesNotContain("tableScan");
    }
}
