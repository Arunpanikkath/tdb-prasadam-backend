package com.tdb.prasadam.item;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

/** How many of an item are ordered for one collection date. Only touched while the item's row is locked. */
@Entity
class ItemDailyCount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long itemId;
    private LocalDate collectionDate;
    private long ordered;

    protected ItemDailyCount() {}

    ItemDailyCount(long itemId, LocalDate collectionDate) {
        this.itemId = itemId;
        this.collectionDate = collectionDate;
    }

    void add(int quantity) {
        ordered += quantity;
    }

    long getOrdered() {
        return ordered;
    }
}
