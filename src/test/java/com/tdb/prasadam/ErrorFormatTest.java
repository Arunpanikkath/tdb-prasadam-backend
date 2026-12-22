package com.tdb.prasadam;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Every kind of failure, including the framework's own, has the same body. */
@Import(ErrorFormatTest.BrokenController.class)
class ErrorFormatTest extends ApiTest {

    @ParameterizedTest
    @ValueSource(
            strings = {"{not json", "", "{\"collectionDate\": \"tomorrow\"}", "{\"items\": [{\"quantity\": 1.5}]}"})
    void unreadable_body(String body) throws Exception {
        expectError(postJson("/api/v1/temples/1/orders", body).andExpect(status().isBadRequest()), "MALFORMED_REQUEST");
    }

    @Test
    void wrong_type_in_path() throws Exception {
        expectError(mvc.perform(get("/api/v1/orders/abc")).andExpect(status().isBadRequest()), VALIDATION_ERROR);
    }

    @Test
    void unknown_path_and_wrong_method() throws Exception {
        expectError(mvc.perform(get("/nope")).andExpect(status().isNotFound()), "NOT_FOUND");
        expectError(
                mvc.perform(delete("/api/v1/orders/1")).andExpect(status().isMethodNotAllowed()), "METHOD_NOT_ALLOWED");
    }

    @Test
    void unexpected_error_does_not_leak_its_cause() throws Exception {
        expectError(mvc.perform(get("/broken")).andExpect(status().isInternalServerError()), "INTERNAL_ERROR")
                .andExpect(jsonPath("$.error.message").value("Something went wrong"));
    }

    private static ResultActions expectError(ResultActions result, String code) throws Exception {
        return result.andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.error.code").value(code))
                .andExpect(jsonPath("$.error.message").isNotEmpty())
                .andExpect(jsonPath("$.error.details").isArray());
    }

    @TestConfiguration
    @RestController
    static class BrokenController {
        @GetMapping("/broken")
        void fail() {
            throw new IllegalStateException("secret");
        }
    }
}
