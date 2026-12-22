package com.tdb.prasadam;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

class DailyCollectionReportApiTest extends ApiTest {

    private static final String COLLECTED_LATER = "2026-12-30";

    @Test
    void report_total_equals_the_sum_of_its_items_to_the_paisa() throws Exception {
        long aravana = createItem("Aravana", "33.33");
        long appam = createItem("Appam", "0.01");
        placeOrder(COLLECTED_LATER, aravana, 3, appam, 1).andExpect(status().isCreated());
        placeOrder("2026-12-31", aravana, 7).andExpect(status().isCreated());
        changePrice(aravana, "40.10");
        placeOrder(COLLECTED_LATER, aravana, 1).andExpect(status().isCreated());

        String body = report(TODAY)
                .andExpect(jsonPath("$.items[0].name").value("Appam"))
                .andExpect(jsonPath("$.items[0].quantity").value(1))
                .andExpect(jsonPath("$.items[1].name").value("Aravana"))
                .andExpect(jsonPath("$.items[1].quantity").value(11))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode report = new ObjectMapper()
                .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                .readTree(body);
        BigDecimal sumOfItems = BigDecimal.ZERO;
        for (JsonNode item : report.get("items")) {
            sumOfItems = sumOfItems.add(item.get("amount").decimalValue());
        }
        BigDecimal sumOfOrders = jdbc.queryForObject("SELECT SUM(total) FROM prasadam_order", BigDecimal.class);
        assertThat(report.get("total").decimalValue())
                .isEqualByComparingTo("373.41") // 10 x 33.33 + 1 x 40.10 + 1 x 0.01
                .isEqualByComparingTo(sumOfItems)
                .isEqualByComparingTo(sumOfOrders);
    }

    @Test
    void cancelled_order_is_not_counted() throws Exception {
        long aravana = createItem("Aravana", "100");
        placeOrder(COLLECTED_LATER, aravana, 1).andExpect(status().isCreated());
        long cancelled = idOf(placeOrder(COLLECTED_LATER, aravana, 2));
        report(TODAY).andExpect(jsonPath("$.total").value(300.00));

        mvc.perform(post("/api/v1/orders/" + cancelled + "/cancel")).andExpect(status().isOk());

        report(TODAY)
                .andExpect(jsonPath("$.total").value(100.00))
                .andExpect(jsonPath("$.items[0].quantity").value(1));
    }

    @Test
    void order_placed_at_0015_ist_is_counted_on_that_date() throws Exception {
        long aravana = createItem("Aravana", "100");
        clock.now = Instant.parse("2026-12-22T18:45:00Z"); // 00:15 IST on the 23rd, still the 22nd in UTC
        placeOrder(COLLECTED_LATER, aravana, 1).andExpect(status().isCreated());

        report("2026-12-23").andExpect(jsonPath("$.total").value(100.00));
        report("2026-12-22").andExpect(jsonPath("$.total").value(0.00));
    }

    @Test
    void day_runs_from_midnight_to_midnight_ist() throws Exception {
        long aravana = createItem("Aravana", "100");
        clock.now = Instant.parse("2026-12-22T18:29:59.999999Z"); // last microsecond of the 22nd
        placeOrder(COLLECTED_LATER, aravana, 1).andExpect(status().isCreated());
        clock.now = Instant.parse("2026-12-22T18:30:00Z"); // midnight, the 23rd begins
        placeOrder(COLLECTED_LATER, aravana, 2).andExpect(status().isCreated());

        report("2026-12-22").andExpect(jsonPath("$.items[0].quantity").value(1));
        report("2026-12-23").andExpect(jsonPath("$.items[0].quantity").value(2));
    }

    @Test
    void day_without_orders_or_another_temple_has_an_empty_report() throws Exception {
        placeOrder(COLLECTED_LATER, createItem("Aravana", "100"), 1).andExpect(status().isCreated());

        report("2026-12-01")
                .andExpect(jsonPath("$.total").value(0.00))
                .andExpect(jsonPath("$.items").isEmpty());
        mvc.perform(get("/api/v1/temples/2/reports/daily-collection").param("date", TODAY))
                .andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void future_or_missing_date_and_unknown_temple_are_rejected() throws Exception {
        String path = "/api/v1/temples/1/reports/daily-collection";
        mvc.perform(get(path).param("date", "2026-12-23"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.details[0].field").value("date"));
        mvc.perform(get(path))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value(VALIDATION_ERROR))
                .andExpect(jsonPath("$.error.details[0].field").value("date"));
        mvc.perform(get("/api/v1/temples/99/reports/daily-collection").param("date", TODAY))
                .andExpect(status().isNotFound());
    }

    private ResultActions report(String date) throws Exception {
        return mvc.perform(get("/api/v1/temples/1/reports/daily-collection").param("date", date))
                .andExpect(status().isOk());
    }

    private void changePrice(long item, String price) throws Exception {
        mvc.perform(put("/api/v1/temples/1/items/" + item)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(itemJson("Aravana", price, true)))
                .andExpect(status().isOk());
    }
}
