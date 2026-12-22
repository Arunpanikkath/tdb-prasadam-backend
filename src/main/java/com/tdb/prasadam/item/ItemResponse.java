package com.tdb.prasadam.item;

import java.math.BigDecimal;

record ItemResponse(Long id, String name, BigDecimal price, boolean active) {

    static ItemResponse of(PrasadamItem item) {
        return new ItemResponse(item.getId(), item.getName(), item.getPrice(), item.isActive());
    }
}
