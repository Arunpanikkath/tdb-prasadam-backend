package com.tdb.prasadam.order;

import com.tdb.prasadam.common.ApiException;
import com.tdb.prasadam.common.BusinessTime;
import com.tdb.prasadam.item.DailyLimits;
import com.tdb.prasadam.item.PrasadamItem;
import com.tdb.prasadam.temple.TempleRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class OrderService {

    private final OrderRepository orders;
    private final DailyLimits dailyLimits;
    private final TempleRepository temples;
    private final BusinessTime time;

    OrderService(OrderRepository orders, DailyLimits dailyLimits, TempleRepository temples, BusinessTime time) {
        this.orders = orders;
        this.dailyLimits = dailyLimits;
        this.temples = temples;
        this.time = time;
    }

    @Transactional
    OrderResponse place(long templeId, OrderRequest request) {
        temples.requireExists(templeId);
        if (request.collectionDate().isBefore(time.today())) {
            throw ApiException.invalid("collectionDate", "must be today or later");
        }

        Map<Long, PrasadamItem> found = dailyLimits.lockItems(templeId, distinctItemIds(request));

        PrasadamOrder order = new PrasadamOrder(templeId, request, time.now());
        for (OrderRequest.Line line : request.items()) {
            PrasadamItem item = requireOrderable(found.get(line.itemId()), line.itemId());
            dailyLimits.reserve(item, request.collectionDate(), line.quantity());
            order.addLine(item, line.quantity());
        }
        return OrderResponse.of(orders.save(order));
    }

    /** The order row is locked first, so of two simultaneous cancels only one gives the limit back. */
    @Transactional
    OrderResponse cancel(long orderId) {
        PrasadamOrder order =
                orders.findAndLockById(orderId).orElseThrow(() -> ApiException.notFound("Order", orderId));
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw ApiException.conflict("ORDER_ALREADY_CANCELLED", "Order " + orderId + " is already cancelled");
        }

        List<Long> itemIds =
                order.getLines().stream().map(line -> line.getItem().getId()).toList();
        dailyLimits.lockItems(order.getTempleId(), itemIds);
        for (OrderLine line : order.getLines()) {
            dailyLimits.release(line.getItem(), order.getCollectionDate(), line.getQuantity());
        }
        order.cancel(time.now());
        return OrderResponse.of(order);
    }

    @Transactional(readOnly = true)
    OrderResponse get(long orderId) {
        return orders.findWithLinesById(orderId)
                .map(OrderResponse::of)
                .orElseThrow(() -> ApiException.notFound("Order", orderId));
    }

    /** Newest first by id. The next page continues below the last id seen, so new orders cannot shift it. */
    @Transactional(readOnly = true)
    OrderPage search(long templeId, OrderSearch search) {
        temples.requireExists(templeId);
        int limit = search.limitOrDefault();
        List<PrasadamOrder> found = orders.findBy(
                search.in(templeId), query -> query.sortBy(Sort.by("id").descending())
                        .limit(limit + 1)
                        .all());
        return OrderPage.of(found, limit);
    }

    private static Set<Long> distinctItemIds(OrderRequest request) {
        Set<Long> ids = new HashSet<>();
        for (OrderRequest.Line line : request.items()) {
            if (!ids.add(line.itemId())) {
                throw ApiException.invalid("items", "item " + line.itemId() + " appears more than once");
            }
        }
        return ids;
    }

    private static PrasadamItem requireOrderable(PrasadamItem item, long itemId) {
        if (item == null) {
            throw ApiException.unprocessable("ITEM_NOT_FOUND", "Item " + itemId + " is not sold at this temple");
        }
        if (!item.isActive()) {
            throw ApiException.unprocessable("ITEM_INACTIVE", item.getName() + " is not available for ordering");
        }
        return item;
    }
}
