package com.tdb.prasadam;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Base for API tests: the whole application over HTTP semantics, on an in-memory H2 with the real migrations. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:prasadam;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000")
@AutoConfigureMockMvc
@Import(ApiTest.TestClockConfig.class)
abstract class ApiTest {

    /** 12:00 IST on 22 December 2026. */
    static final Instant NOON = Instant.parse("2026-12-22T06:30:00Z");

    static final int THREADS = 20;

    static final String TODAY = "2026-12-22";

    static final String VALIDATION_ERROR = "VALIDATION_ERROR";

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected JdbcTemplate jdbc;

    @Autowired
    protected TestClock clock;

    @BeforeEach
    void resetState() {
        clock.now = NOON;
        jdbc.update("DELETE FROM order_line");
        jdbc.update("DELETE FROM prasadam_order");
        jdbc.update("DELETE FROM item_daily_count");
        jdbc.update("DELETE FROM prasadam_item");
    }

    protected ResultActions postJson(String path, String body) throws Exception {
        return mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    protected static String itemJson(String name, String price, boolean active) {
        return """
                {"name": "%s", "price": %s, "active": %s}""".formatted(name, price, active);
    }

    protected long createItem(String name, String price) throws Exception {
        return idOf(postJson("/api/v1/temples/1/items", itemJson(name, price, true)));
    }

    /** An otherwise valid order; {@code lines} are itemId, quantity pairs. */
    protected static String orderJson(String phone, String date, long... lines) {
        StringBuilder items = new StringBuilder();
        for (int i = 0; i < lines.length; i += 2) {
            items.append(i == 0 ? "" : ",")
                    .append("{\"itemId\": %d, \"quantity\": %d}".formatted(lines[i], lines[i + 1]));
        }
        return """
                {"devoteeName": "Lakshmi", "phone": "%s", "collectionCounter": "Pamba",
                 "collectionDate": "%s", "items": [%s]}"""
                .formatted(phone, date, items);
    }

    protected ResultActions placeOrder(String date, long... lines) throws Exception {
        return postJson("/api/v1/temples/1/orders", orderJson("9876543210", date, lines));
    }

    protected static long idOf(ResultActions created) throws Exception {
        String body = created.andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    protected interface Request {
        int send(int i) throws Exception;
    }

    /** Sends all requests at the same moment and returns their HTTP statuses. */
    protected static List<Integer> simultaneously(Request request) throws Exception {
        CountDownLatch ready = new CountDownLatch(THREADS);
        CountDownLatch go = new CountDownLatch(1);
        try (ExecutorService pool = Executors.newFixedThreadPool(THREADS)) {
            List<Future<Integer>> futures = new ArrayList<>();
            for (int i = 0; i < THREADS; i++) {
                int n = i;
                Callable<Integer> task = () -> {
                    ready.countDown();
                    go.await();
                    return request.send(n);
                };
                futures.add(pool.submit(task));
            }
            ready.await();
            go.countDown();
            List<Integer> statuses = new ArrayList<>();
            for (Future<Integer> future : futures) {
                statuses.add(future.get());
            }
            return statuses;
        }
    }

    protected long orderedOn(String date, long item) {
        return jdbc.queryForObject(
                "SELECT ordered FROM item_daily_count WHERE item_id = ? AND collection_date = ?",
                Long.class,
                item,
                java.sql.Date.valueOf(date));
    }

    protected static String limitedJson(String name, int limit) {
        return """
                {"name": "%s", "price": 100, "active": true, "dailyLimit": %d}"""
                .formatted(name, limit);
    }

    protected long createLimited(String name, int limit) throws Exception {
        return idOf(postJson("/api/v1/temples/1/items", limitedJson(name, limit)));
    }

    static class TestClock extends Clock {
        volatile Instant now = NOON;

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            throw new UnsupportedOperationException();
        }
    }

    @TestConfiguration
    static class TestClockConfig {
        @Bean
        @Primary
        TestClock testClock() {
            return new TestClock();
        }
    }
}
