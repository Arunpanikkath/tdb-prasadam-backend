package com.tdb.prasadam.order;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

interface OrderRepository extends JpaRepository<PrasadamOrder, Long>, JpaSpecificationExecutor<PrasadamOrder> {

    /** Loads the order, its lines and their items in one query. */
    @EntityGraph(attributePaths = "lines.item")
    Optional<PrasadamOrder> findWithLinesById(long id);

    /** SELECT ... FOR UPDATE. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PrasadamOrder> findAndLockById(long id);

    /** Amounts use the price on the order line, so later price changes do not alter past days. */
    @Query(
            """
            SELECT new com.tdb.prasadam.order.ItemTotal(i.id, i.name, SUM(l.quantity), SUM(l.unitPrice * l.quantity))
            FROM OrderLine l JOIN l.order o JOIN l.item i
            WHERE o.templeId = :templeId AND o.createdAt >= :from AND o.createdAt < :to AND o.status = PLACED
            GROUP BY i.id, i.name
            ORDER BY i.name, i.id""")
    List<ItemTotal> totalsPerItem(long templeId, Instant from, Instant to);
}
