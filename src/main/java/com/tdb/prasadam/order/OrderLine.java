package com.tdb.prasadam.order;

import com.tdb.prasadam.item.PrasadamItem;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;

@Entity
class OrderLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private PrasadamOrder order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    private PrasadamItem item;

    private int quantity;

    /** The item's price when the order was placed. */
    private BigDecimal unitPrice;

    protected OrderLine() {}

    OrderLine(PrasadamOrder order, PrasadamItem item, int quantity) {
        this.order = order;
        this.item = item;
        this.quantity = quantity;
        this.unitPrice = item.getPrice();
    }

    BigDecimal lineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    PrasadamItem getItem() {
        return item;
    }

    int getQuantity() {
        return quantity;
    }

    BigDecimal getUnitPrice() {
        return unitPrice;
    }
}
