package com.tdb.prasadam.item;

import com.tdb.prasadam.common.ApiException;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Keeps orders within each item's daily limit.
 *
 * <p>Callers first lock the items, then change the counts, in one transaction. The lock makes simultaneous orders for
 * an item take turns, so each one sees the count left by the one before.
 */
@Service
@Transactional(propagation = Propagation.MANDATORY)
public class DailyLimits {

    private final ItemRepository items;
    private final ItemDailyCountRepository counts;

    DailyLimits(ItemRepository items, ItemDailyCountRepository counts) {
        this.items = items;
        this.counts = counts;
    }

    /**
     * Locks the temple's items until the transaction ends and returns them by id; unknown ids are left out. Always in id
     * order, so two orders for the same items cannot each hold a lock the other needs.
     */
    public Map<Long, PrasadamItem> lockItems(long templeId, Collection<Long> itemIds) {
        Map<Long, PrasadamItem> locked = new HashMap<>();
        for (Long id : new TreeSet<>(itemIds)) {
            items.findAndLockByIdAndTempleId(id, templeId).ifPresent(item -> locked.put(id, item));
        }
        return locked;
    }

    /** Counts the quantity even for an item without a limit, so a limit added later starts from the true count. */
    public void reserve(PrasadamItem item, LocalDate date, int quantity) {
        ItemDailyCount count = counts.findByItemIdAndCollectionDate(item.getId(), date)
                .orElseGet(() -> counts.save(new ItemDailyCount(item.getId(), date)));
        if (item.getDailyLimit() != null && count.getOrdered() + quantity > item.getDailyLimit()) {
            long left = Math.max(0, item.getDailyLimit() - count.getOrdered());
            throw ApiException.conflict(
                    "DAILY_LIMIT_EXCEEDED", "Only %d %s left for %s".formatted(left, item.getName(), date));
        }
        count.add(quantity);
    }

    /** Gives back what an order reserved. */
    public void release(PrasadamItem item, LocalDate date, int quantity) {
        counts.findByItemIdAndCollectionDate(item.getId(), date).orElseThrow().add(-quantity);
    }
}
