package com.tdb.prasadam;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class DailyLimitApiTest extends ApiTest {

    private static final String DAY = "2026-12-25";

    @Test
    void with_limit_5_and_4_ordered_an_order_for_2_is_rejected_and_for_1_succeeds() throws Exception {
        long aravana = createLimited("Aravana", 5);
        placeOrder(DAY, aravana, 4).andExpect(status().isCreated());

        placeOrder(DAY, aravana, 2)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("DAILY_LIMIT_EXCEEDED"))
                .andExpect(jsonPath("$.error.message").value("Only 1 Aravana left for 2026-12-25"));
        placeOrder(DAY, aravana, 1).andExpect(status().isCreated());
        placeOrder(DAY, aravana, 1).andExpect(status().isConflict());
    }

    @Test
    void of_20_simultaneous_orders_against_a_limit_of_5_exactly_5_succeed() throws Exception {
        long aravana = createLimited("Aravana", 5);

        List<Integer> statuses = simultaneously(
                i -> placeOrder(DAY, aravana, 1).andReturn().getResponse().getStatus());

        assertThat(statuses).filteredOn(s -> s == 201).hasSize(5);
        assertThat(statuses).filteredOn(s -> s == 409).hasSize(15);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM prasadam_order", Long.class))
                .isEqualTo(5);
        assertThat(orderedOn(DAY, aravana)).isEqualTo(5);
    }

    @Test
    void simultaneous_orders_listing_items_in_opposite_order_do_not_deadlock() throws Exception {
        long aravana = createLimited("Aravana", 100);
        long appam = createLimited("Appam", 100);

        List<Integer> statuses = simultaneously(
                i -> (i % 2 == 0 ? placeOrder(DAY, aravana, 1, appam, 1) : placeOrder(DAY, appam, 1, aravana, 1))
                        .andReturn()
                        .getResponse()
                        .getStatus());

        assertThat(statuses).hasSize(THREADS).containsOnly(201);
    }

    @Test
    void each_collection_date_has_its_own_limit() throws Exception {
        long aravana = createLimited("Aravana", 5);

        placeOrder(DAY, aravana, 5).andExpect(status().isCreated());
        placeOrder("2026-12-26", aravana, 5).andExpect(status().isCreated());
    }

    @Test
    void a_refused_order_uses_up_nothing() throws Exception {
        long appam = createLimited("Appam", 10);
        long aravana = createLimited("Aravana", 5);

        placeOrder(DAY, appam, 10, aravana, 6).andExpect(status().isConflict());

        placeOrder(DAY, appam, 10).andExpect(status().isCreated());
    }

    @Test
    void a_limit_added_later_counts_earlier_orders() throws Exception {
        long aravana = createItem("Aravana", "100");
        placeOrder(DAY, aravana, 4).andExpect(status().isCreated());
        setLimit(aravana, 5);

        placeOrder(DAY, aravana, 2).andExpect(status().isConflict());
        placeOrder(DAY, aravana, 1).andExpect(status().isCreated());
    }

    @Test
    void a_limit_lowered_below_what_is_ordered_stops_new_orders_only() throws Exception {
        long aravana = createLimited("Aravana", 5);
        placeOrder(DAY, aravana, 5).andExpect(status().isCreated());
        setLimit(aravana, 3);

        placeOrder(DAY, aravana, 1)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.message").value("Only 0 Aravana left for 2026-12-25"));
        assertThat(orderedOn(DAY, aravana)).isEqualTo(5);
    }

    @Test
    void limit_below_1_is_rejected() throws Exception {
        postJson("/api/v1/temples/1/items", limitedJson("Aravana", 0))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.details[0].field").value("dailyLimit"));
    }

    private void setLimit(long item, int limit) throws Exception {
        mvc.perform(put("/api/v1/temples/1/items/" + item)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(limitedJson("Aravana", limit)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dailyLimit").value(limit));
    }
}
