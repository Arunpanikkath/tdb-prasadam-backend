package com.tdb.prasadam;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** Base for API tests: the whole application over HTTP semantics, on an in-memory H2 with the real migrations. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:prasadam;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000")
@AutoConfigureMockMvc
abstract class ApiTest {

    @Autowired
    protected MockMvc mvc;
}
