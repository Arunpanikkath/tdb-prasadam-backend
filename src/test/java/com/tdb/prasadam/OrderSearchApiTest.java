package com.tdb.prasadam;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.web.servlet.ResultActions;

class OrderSearchApiTest extends ApiTest {

    private static final String LAKSHMI = "9876543210";
    private static final String RAVI = "9123456780";

    private long item;

    @BeforeEach
    void createItem() throws Exception {
        item = createItem("Aravana", "100");
    }

    @Test
    void searching_by_phone_returns_only_that_devotees_orders() throws Exception {
        long first = order(LAKSHMI, "2026-12-24");
        order(RAVI, "2026-12-24");
        long second = order(LAKSHMI, "2026-12-25");

        search("phone", LAKSHMI).andExpect(jsonPath("$.orders[*].id", contains((int) second, (int) first)));
        search("phone", "+91 98765 43210")
                .andExpect(jsonPath("$.orders.length()").value(2));
        search("phone", " 919876543210") // what "+919876543210" in a URL decodes to
                .andExpect(jsonPath("$.orders.length()").value(2));
        search("phone", "9000000000").andExpect(jsonPath("$.orders").isEmpty());
    }

    @Test
    void date_and_status_filters_combine() throws Exception {
        long placed = order(LAKSHMI, "2026-12-24");
        long cancelled = order(RAVI, "2026-12-24");
        long otherDay = order(LAKSHMI, "2026-12-25");
        jdbc.update("UPDATE prasadam_order SET status = 'CANCELLED' WHERE id = ?", cancelled);

        search("collectionDate", "2026-12-24")
                .andExpect(jsonPath("$.orders[*].id", contains((int) cancelled, (int) placed)));
        search("status", "PLACED").andExpect(jsonPath("$.orders[*].id", contains((int) otherDay, (int) placed)));
        search("collectionDate", "2026-12-24", "status", "CANCELLED")
                .andExpect(jsonPath("$.orders[*].id", contains((int) cancelled)));
    }

    @Test
    void next_pages_have_no_repeats_or_gaps_even_when_new_orders_arrive() throws Exception {
        List<Integer> expected = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            expected.addFirst((int) order(LAKSHMI, "2026-12-24"));
        }

        List<Integer> seen = new ArrayList<>();
        Integer cursor = null;
        do {
            String body = (cursor == null ? search("limit", "3") : search("limit", "3", "cursor", "" + cursor))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            seen.addAll(JsonPath.read(body, "$.orders[*].id"));
            cursor = JsonPath.read(body, "$.nextCursor");
            order(RAVI, "2026-12-24"); // arrives while staff are paging
        } while (cursor != null);

        assertThat(seen).isEqualTo(expected);
    }

    @Test
    void full_last_page_has_no_next_cursor() throws Exception {
        order(LAKSHMI, "2026-12-24");
        order(LAKSHMI, "2026-12-24");

        search("limit", "2")
                .andExpect(jsonPath("$.orders.length()").value(2))
                .andExpect(jsonPath("$.nextCursor").isEmpty());
    }

    @Test
    void orders_of_another_temple_are_not_listed() throws Exception {
        order(LAKSHMI, "2026-12-24");

        mvc.perform(get("/api/v1/temples/2/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orders").isEmpty());
        mvc.perform(get("/api/v1/temples/99/orders")).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @CsvSource({
        "phone,123",
        "status,EATEN",
        "collectionDate,24-12-2026",
        "limit,0",
        "limit,101",
        "cursor,0",
        "cursor,abc"
    })
    void invalid_parameter_is_rejected(String name, String value) throws Exception {
        mvc.perform(get("/api/v1/temples/1/orders").param(name, value))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value(VALIDATION_ERROR))
                .andExpect(jsonPath("$.error.details[0].field").value(name));
    }

    private long order(String phone, String date) throws Exception {
        return idOf(postJson("/api/v1/temples/1/orders", orderJson(phone, date, item, 1)));
    }

    private ResultActions search(String... params) throws Exception {
        var request = get("/api/v1/temples/1/orders");
        for (int i = 0; i < params.length; i += 2) {
            request.param(params[i], params[i + 1]);
        }
        return mvc.perform(request).andExpect(status().isOk());
    }
}
