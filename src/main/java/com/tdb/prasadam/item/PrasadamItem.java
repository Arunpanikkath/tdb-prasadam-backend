package com.tdb.prasadam.item;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;

@Entity
public class PrasadamItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long templeId;
    private String name;
    private BigDecimal price;
    private boolean active;

    /** Most that can be ordered for one collection date; null means no limit. */
    private Integer dailyLimit;

    protected PrasadamItem() {}

    PrasadamItem(long templeId, ItemRequest request) {
        this.templeId = templeId;
        replaceWith(request);
    }

    final void replaceWith(ItemRequest request) {
        this.name = request.name().strip();
        this.price = request.price().setScale(2); // validated to have at most 2 decimals, so nothing is rounded
        this.active = request.active();
        this.dailyLimit = request.dailyLimit();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public boolean isActive() {
        return active;
    }

    Integer getDailyLimit() {
        return dailyLimit;
    }
}
