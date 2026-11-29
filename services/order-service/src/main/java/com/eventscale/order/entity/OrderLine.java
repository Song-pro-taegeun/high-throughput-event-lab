package com.eventscale.order.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "order_lines")
public class OrderLine {
    /** 주문 상품 행의 내부 식별자입니다. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 이 상품 행을 소유하는 주문입니다. DB에는 order_id 외래 키로 저장됩니다. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private PurchaseOrder order;

    /** 상품 서비스에서 관리하는 상품 ID입니다. */
    @Column(name = "product_id", nullable = false)
    private Long productId;

    /** 주문 생성 시점의 상품 이름 스냅샷입니다. */
    @Column(name = "product_name", nullable = false, length = 200)
    private String productName;

    /** 주문 생성 시점의 상품 단가 스냅샷입니다. */
    @Column(name = "unit_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal unitPrice;

    /** 주문한 상품 수량입니다. */
    @Column(nullable = false)
    private int quantity;

    protected OrderLine() {
    }

    OrderLine(PurchaseOrder order, Long productId, String productName, BigDecimal unitPrice, int quantity) {
        this.order = order;
        this.productId = productId;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }
}
