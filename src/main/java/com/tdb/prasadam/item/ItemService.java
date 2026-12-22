package com.tdb.prasadam.item;

import com.tdb.prasadam.common.ApiException;
import com.tdb.prasadam.temple.TempleRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ItemService {

    private final ItemRepository items;
    private final TempleRepository temples;

    ItemService(ItemRepository items, TempleRepository temples) {
        this.items = items;
        this.temples = temples;
    }

    @Transactional
    ItemResponse create(long templeId, ItemRequest request) {
        temples.requireExists(templeId);
        return save(new PrasadamItem(templeId, request));
    }

    @Transactional
    ItemResponse replace(long templeId, long itemId, ItemRequest request) {
        PrasadamItem item = find(templeId, itemId);
        item.replaceWith(request);
        return save(item);
    }

    @Transactional(readOnly = true)
    ItemResponse get(long templeId, long itemId) {
        return ItemResponse.of(find(templeId, itemId));
    }

    @Transactional(readOnly = true)
    List<ItemResponse> list(long templeId) {
        temples.requireExists(templeId);
        return items.findByTempleIdOrderById(templeId).stream()
                .map(ItemResponse::of)
                .toList();
    }

    private PrasadamItem find(long templeId, long itemId) {
        return items.findByIdAndTempleId(itemId, templeId).orElseThrow(() -> ApiException.notFound("Item", itemId));
    }

    /** The unique constraint decides, so two simultaneous creates cannot both succeed. */
    private ItemResponse save(PrasadamItem item) {
        try {
            return ItemResponse.of(items.saveAndFlush(item));
        } catch (DataIntegrityViolationException e) {
            throw ApiException.conflict(
                    "ITEM_NAME_TAKEN", "This temple already has an item named '" + item.getName() + "'");
        }
    }
}
