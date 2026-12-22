package com.tdb.prasadam;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import liquibase.Liquibase;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.junit.jupiter.api.Test;

/** Upgrades a database that already holds orders, using its own empty H2 rather than the application's. */
class DailyCountMigrationTest {

    @Test
    void existing_placed_orders_are_counted_per_item_and_collection_date() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:upgrade");
                Statement sql = connection.createStatement();
                Liquibase liquibase = new Liquibase(
                        "db/changelog/db.changelog-master.yaml",
                        new ClassLoaderResourceAccessor(),
                        DatabaseFactory.getInstance()
                                .findCorrectDatabaseImplementation(new JdbcConnection(connection)))) {
            // Back to the schema before daily limits: undo every changeset from 005 on
            liquibase.update("");
            sql.execute("SET @before = SELECT MIN(orderexecuted) FROM databasechangelog WHERE id LIKE '005-%'");
            liquibase.rollback(count(sql, "SELECT COUNT(*) FROM databasechangelog WHERE orderexecuted >= @before"), "");

            sql.execute("INSERT INTO prasadam_item (id, temple_id, name, price, active) VALUES"
                    + " (1, 1, 'Aravana', 100, TRUE), (2, 1, 'Appam', 50, TRUE)");
            sql.execute("INSERT INTO prasadam_order (id, temple_id, devotee_name, phone, collection_counter,"
                    + " collection_date, status, total, created_at) VALUES"
                    + " (1, 1, 'A', '9876543210', 'Pamba', '2026-12-25', 'PLACED', 0, CURRENT_TIMESTAMP),"
                    + " (2, 1, 'B', '9876543210', 'Pamba', '2026-12-25', 'PLACED', 0, CURRENT_TIMESTAMP),"
                    + " (3, 1, 'C', '9876543210', 'Pamba', '2026-12-26', 'PLACED', 0, CURRENT_TIMESTAMP),"
                    + " (4, 1, 'D', '9876543210', 'Pamba', '2026-12-25', 'CANCELLED', 0, CURRENT_TIMESTAMP)");
            sql.execute("INSERT INTO order_line (order_id, item_id, quantity, unit_price) VALUES"
                    + " (1, 1, 2, 100), (1, 2, 1, 50), (2, 1, 3, 100), (3, 1, 4, 100), (4, 1, 9, 100)");

            liquibase.update("");

            assertThat(rows(sql, "SELECT item_id, collection_date, ordered FROM item_daily_count ORDER BY 1, 2"))
                    .containsExactly("1 2026-12-25 5", "1 2026-12-26 4", "2 2026-12-25 1");
        }
    }

    private static int count(Statement sql, String query) throws Exception {
        try (ResultSet result = sql.executeQuery(query)) {
            result.next();
            return result.getInt(1);
        }
    }

    private static List<String> rows(Statement sql, String query) throws Exception {
        List<String> rows = new ArrayList<>();
        try (ResultSet result = sql.executeQuery(query)) {
            while (result.next()) {
                rows.add(result.getString(1) + " " + result.getString(2) + " " + result.getString(3));
            }
        }
        return rows;
    }
}
