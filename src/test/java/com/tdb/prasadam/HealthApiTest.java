package com.tdb.prasadam;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class HealthApiTest extends ApiTest {

    @Test
    void health_reports_up() throws Exception {
        mvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void openapi_document_is_served() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/health'].get.summary").exists())
                .andExpect(jsonPath("$.paths['/api/v1/temples/{templeId}/orders'].post.responses['201']")
                        .exists())
                .andExpect(jsonPath("$.paths['/api/v1/temples/{templeId}/items'].post.responses['201']")
                        .exists())
                .andExpect(jsonPath("$.paths['/api/v1/temples/{templeId}/orders'].post.responses['200']")
                        .doesNotExist());
    }
}
