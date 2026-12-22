package com.tdb.prasadam;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;

class OrderApiTest extends ApiTest {

    private long aravana;
    private long appam;

    @BeforeEach
    void createItems() throws Exception {
        aravana = createItem("Aravana", "100");
        appam = createItem("Appam", "50");
    }

    @Test
    void order_total_is_250_for_2_aravana_and_1_appam() throws Exception {
        long id = idOf(placeOrder("2026-12-25", aravana, 2, appam, 1));

        mvc.perform(get("/api/v1/orders/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(250.00))
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.devoteeName").value("Lakshmi"))
                .andExpect(jsonPath("$.phone").value("9876543210"))
                .andExpect(jsonPath("$.collectionCounter").value("Pamba"))
                .andExpect(jsonPath("$.collectionDate").value("2026-12-25"))
                .andExpect(jsonPath("$.createdAt").value("2026-12-22T06:30:00Z"))
                .andExpect(jsonPath("$.items[0].lineTotal").value(200.00))
                .andExpect(jsonPath("$.items[1].lineTotal").value(50.00));
    }

    @Test
    void order_for_an_inactive_item_is_rejected() throws Exception {
        replaceAravana("100", false);

        placeOrder(TODAY, appam, 1, aravana, 1)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error.code").value("ITEM_INACTIVE"));
    }

    @Test
    void later_price_change_does_not_alter_an_existing_order() throws Exception {
        long id = idOf(placeOrder(TODAY, aravana, 2));
        replaceAravana("120", true);

        mvc.perform(get("/api/v1/orders/" + id)).andExpect(jsonPath("$.total").value(200.00));
    }

    @Test
    void total_sent_by_the_client_is_ignored() throws Exception {
        String body = orderJson("9876543210", TODAY, aravana, 1).replaceFirst("\\{", "{\"total\": 1, ");

        postJson("/api/v1/temples/1/orders", body)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(100.00));
    }

    @Test
    void unknown_item_or_item_of_another_temple_is_rejected() throws Exception {
        placeOrder(TODAY, 999_999, 1)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error.code").value("ITEM_NOT_FOUND"));
        postJson("/api/v1/temples/2/orders", orderJson("9876543210", TODAY, aravana, 1))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void same_item_twice_is_rejected() throws Exception {
        placeOrder(TODAY, aravana, 1, aravana, 2)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.details[0].field").value("items"));
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1, 1001})
    void quantity_out_of_range_is_rejected(long quantity) throws Exception {
        placeOrder(TODAY, aravana, quantity)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.details[0].field").value("items[0].quantity"));
    }

    @Test
    void order_without_items_is_rejected() throws Exception {
        placeOrder(TODAY)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value(VALIDATION_ERROR));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345", "5876543210", "98765432101", "98765abc10", ""})
    void invalid_phone_is_rejected(String phone) throws Exception {
        postJson("/api/v1/temples/1/orders", orderJson(phone, TODAY, aravana, 1))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.details[0].field").value("phone"));
    }

    @ParameterizedTest
    @CsvSource({
        "+91 98765 43210,9876543210",
        "09876543210,9876543210",
        "919876543210,9876543210",
        "9198765432,9198765432"
    })
    void phone_is_stored_as_ten_digits(String typed, String stored) throws Exception {
        postJson("/api/v1/temples/1/orders", orderJson(typed, TODAY, aravana, 1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.phone").value(stored));
    }

    @Test
    void past_collection_date_is_judged_in_ist() throws Exception {
        clock.now = Instant.parse("2026-12-22T18:45:00Z"); // 00:15 IST on the 23rd

        placeOrder("2026-12-22", aravana, 1)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.details[0].field").value("collectionDate"));
        placeOrder("2026-12-23", aravana, 1).andExpect(status().isCreated());
    }

    @Test
    void unknown_temple_or_order_is_not_found() throws Exception {
        postJson("/api/v1/temples/99/orders", orderJson("9876543210", TODAY, aravana, 1))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/orders/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.message").value("Order 999999 not found"));
    }

    private void replaceAravana(String price, boolean active) throws Exception {
        mvc.perform(put("/api/v1/temples/1/items/" + aravana)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(itemJson("Aravana", price, active)))
                .andExpect(status().isOk());
    }
}
