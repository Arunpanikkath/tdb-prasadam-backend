package com.tdb.prasadam.order;

import com.tdb.prasadam.item.PrasadamItem;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
class PrasadamOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long templeId;
    private String devoteeName;
    private String phone;
    private String collectionCounter;
    private LocalDate collectionDate;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private OrderStatus status;

    private BigDecimal total;
    private Instant createdAt;
    private Instant cancelledAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<OrderLine> lines = new ArrayList<>();

    protected PrasadamOrder() {}

    PrasadamOrder(long templeId, OrderRequest request, Instant createdAt) {
        this.templeId = templeId;
        this.devoteeName = request.devoteeName().strip();
        this.phone = PhoneNumber.normalise(request.phone());
        this.collectionCounter = request.collectionCounter().strip();
        this.collectionDate = request.collectionDate();
        this.status = OrderStatus.PLACED;
        this.total = BigDecimal.ZERO;
        this.createdAt = createdAt;
    }

    /** The only way to add a line, so the total always equals the sum of the lines. */
    void addLine(PrasadamItem item, int quantity) {
        OrderLine line = new OrderLine(this, item, quantity);
        lines.add(line);
        total = total.add(line.lineTotal());
    }

    void cancel(Instant at) {
        status = OrderStatus.CANCELLED;
        cancelledAt = at;
    }

    Long getId() {
        return id;
    }

    Long getTempleId() {
        return templeId;
    }

    String getDevoteeName() {
        return devoteeName;
    }

    String getPhone() {
        return phone;
    }

    String getCollectionCounter() {
        return collectionCounter;
    }

    LocalDate getCollectionDate() {
        return collectionDate;
    }

    OrderStatus getStatus() {
        return status;
    }

    BigDecimal getTotal() {
        return total;
    }

    Instant getCreatedAt() {
        return createdAt;
    }

    Instant getCancelledAt() {
        return cancelledAt;
    }

    List<OrderLine> getLines() {
        return lines;
    }
}
