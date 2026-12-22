package com.tdb.prasadam.item;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface ItemDailyCountRepository extends JpaRepository<ItemDailyCount, Long> {

    Optional<ItemDailyCount> findByItemIdAndCollectionDate(long itemId, LocalDate collectionDate);
}
