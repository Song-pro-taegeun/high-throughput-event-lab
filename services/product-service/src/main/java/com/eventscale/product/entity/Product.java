package com.eventscale.product.entity;

import com.eventscale.common.web.ConflictException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class Product {
    /** 상품 테이블의 내부 식별자입니다. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 조회 및 주문 스냅샷에 노출되는 상품 이름입니다. */
    @Column(nullable = false, length = 200)
    private String name;

    /** 현재 상품 판매 단가입니다. 주문 시점에는 주문 라인에 스냅샷으로 복사됩니다. */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    /** 현재 주문 가능한 재고 수량입니다. */
    @Column(nullable = false)
    private long stock;

    /** 동시 재고 변경의 유실 갱신을 감지하기 위한 JPA 낙관적 락 버전입니다. */
    @Version
    @Column(nullable = false)
    private long version;

    /** 상품이 최초 등록된 시각입니다. */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /** 가격이나 재고 등 상품 상태가 마지막으로 변경된 시각입니다. */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Product() {
    }

    public Product(String name, BigDecimal price, long stock) {
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public void validateStock(int quantity) {
        if (quantity <= 0 || stock < quantity) {
            throw new ConflictException("상품 재고가 부족합니다. productId=" + id + ", stock=" + stock + ", requested=" + quantity);
        }
    }

    public void decreaseStock(int quantity) {
        validateStock(quantity);
        stock -= quantity;
        updatedAt = LocalDateTime.now();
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

    public long getStock() {
        return stock;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
