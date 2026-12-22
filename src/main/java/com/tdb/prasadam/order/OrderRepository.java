package com.tdb.prasadam.order;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

interface OrderRepository extends JpaRepository<PrasadamOrder, Long> {

    /** Loads the order, its lines and their items in one query. */
    @EntityGraph(attributePaths = "lines.item")
    Optional<PrasadamOrder> findWithLinesById(long id);
}
