package com.tdb.prasadam;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;

class ItemApiTest extends ApiTest {

    private static final String ITEMS = "/api/v1/temples/1/items";

    @Test
    void temples_are_seeded() throws Exception {
        mvc.perform(get("/api/v1/temples")).andExpect(status().isOk()).andExpect(jsonPath("$[*].id", contains(1, 2)));
    }

    @Test
    void item_can_be_created_read_and_listed() throws Exception {
        long id = createItem(" Aravana ", "100.5");

        mvc.perform(get(ITEMS + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Aravana"))
                .andExpect(jsonPath("$.price").value(100.50))
                .andExpect(jsonPath("$.active").value(true));
        mvc.perform(get(ITEMS)).andExpect(jsonPath("$[*].name", contains("Aravana")));
        mvc.perform(get("/api/v1/temples/2/items")).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void item_can_be_replaced() throws Exception {
        long id = createItem("Appam", "50");

        mvc.perform(put(ITEMS + "/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(itemJson("Unniyappam", "55", false)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Unniyappam"))
                .andExpect(jsonPath("$.price").value(55.00))
                .andExpect(jsonPath("$.active").value(false));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "10.005", "1000000", "null"})
    void invalid_price_is_rejected(String price) throws Exception {
        postJson(ITEMS, itemJson("Aravana", price, true))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value(VALIDATION_ERROR))
                .andExpect(jsonPath("$.error.details[0].field").value("price"));
    }

    @Test
    void every_invalid_field_is_reported() throws Exception {
        postJson(ITEMS, "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.details.length()").value(3));
    }

    @Test
    void duplicate_name_in_a_temple_is_a_conflict() throws Exception {
        createItem("Aravana", "100");

        postJson(ITEMS, itemJson("Aravana", "120", true))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("ITEM_NAME_TAKEN"));
        postJson("/api/v1/temples/2/items", itemJson("Aravana", "120", true)).andExpect(status().isCreated());
    }

    @Test
    void item_name_is_unique_whatever_its_case() throws Exception {
        createItem("Aravana", "100");

        postJson(ITEMS, itemJson("ARAVANA", "120", true)).andExpect(status().isConflict());
    }

    @Test
    void renaming_to_a_taken_name_is_a_conflict() throws Exception {
        createItem("Aravana", "100");
        long appam = createItem("Appam", "50");

        mvc.perform(put(ITEMS + "/" + appam)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(itemJson("Aravana", "50", true)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("ITEM_NAME_TAKEN"));
        mvc.perform(get(ITEMS + "/" + appam)).andExpect(jsonPath("$.name").value("Appam"));
    }

    @Test
    void unknown_temple_or_item_is_not_found() throws Exception {
        long id = createItem("Aravana", "100");

        postJson("/api/v1/temples/99/items", itemJson("Aravana", "100", true)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/temples/99/items")).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/temples/2/items/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
    }
}
