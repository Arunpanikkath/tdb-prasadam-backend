package com.tdb.prasadam;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

class CancellationApiTest extends ApiTest {

    private static final String DAY = "2026-12-25";

    @Test
    void cancelling_an_order_makes_its_daily_limit_available_again() throws Exception {
        long aravana = createLimited("Aravana", 5);
        long appam = createLimited("Appam", 5);
        long order = idOf(placeOrder(DAY, aravana, 5, appam, 2));
        placeOrder(DAY, aravana, 1).andExpect(status().isConflict());

        cancel(order)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.cancelledAt").value("2026-12-22T06:30:00Z"));

        mvc.perform(get("/api/v1/orders/" + order))
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        placeOrder(DAY, aravana, 5, appam, 5).andExpect(status().isCreated());
    }

    @Test
    void cancelling_twice_is_a_conflict_and_frees_the_limit_once() throws Exception {
        long aravana = createLimited("Aravana", 5);
        placeOrder(DAY, aravana, 3).andExpect(status().isCreated());
        long order = idOf(placeOrder(DAY, aravana, 2));
        cancel(order).andExpect(status().isOk());

        cancel(order)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("ORDER_ALREADY_CANCELLED"));

        assertThat(orderedOn(DAY, aravana)).isEqualTo(3);
    }

    @Test
    void of_20_simultaneous_cancels_only_one_succeeds() throws Exception {
        long aravana = createItem("Aravana", "100");
        placeOrder(DAY, aravana, 100).andExpect(status().isCreated());
        long order = idOf(placeOrder(DAY, aravana, 2));

        List<Integer> statuses =
                simultaneously(i -> cancel(order).andReturn().getResponse().getStatus());

        assertThat(statuses).filteredOn(s -> s == 200).hasSize(1);
        assertThat(statuses).filteredOn(s -> s == 409).hasSize(THREADS - 1);
        assertThat(orderedOn(DAY, aravana)).isEqualTo(100);
    }

    @Test
    void unknown_order_cannot_be_cancelled() throws Exception {
        cancel(999_999).andExpect(status().isNotFound());
    }

    private ResultActions cancel(long order) throws Exception {
        return mvc.perform(post("/api/v1/orders/" + order + "/cancel"));
    }
}
