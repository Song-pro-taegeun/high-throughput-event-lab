package com.eventscale.order.entity;

import com.eventscale.order.domain.OrderStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class PurchaseOrder {
    /** 주문 테이블의 내부 식별자이자 주문 번호입니다. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 주문을 생성한 회원 ID입니다. */
    @Column(name = "member_id", nullable = false)
    private Long memberId;

    /** 주문 처리 상태입니다. PENDING에서 CONFIRMED 또는 REJECTED로 전이됩니다. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderStatus status;

    /** 재고 부족 등으로 주문이 거절된 원인입니다. 확정 전에는 비어 있습니다. */
    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    /** 모든 주문 라인의 단가와 수량을 합산한 주문 총액입니다. */
    @Column(name = "total_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAmount;

    /** 주문에 포함된 상품 라인 목록입니다. 주문이 라인의 생명주기를 관리합니다. */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderLine> lines = new ArrayList<>();

    /** 주문이 생성된 시각입니다. */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected PurchaseOrder() {
    }

    public PurchaseOrder(Long memberId) {
        this.memberId = memberId;
        this.status = OrderStatus.PENDING;
        this.totalAmount = BigDecimal.ZERO;
        this.createdAt = LocalDateTime.now();
    }

    public void addLine(Long productId, String productName, BigDecimal unitPrice, int quantity) {
        lines.add(new OrderLine(this, productId, productName, unitPrice, quantity));
        totalAmount = totalAmount.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }

    public boolean confirm() {
        if (status != OrderStatus.PENDING) {
            return false;
        }
        status = OrderStatus.CONFIRMED;
        return true;
    }

    public boolean reject(String reason) {
        if (status != OrderStatus.PENDING) {
            return false;
        }
        status = OrderStatus.REJECTED;
        rejectionReason = reason;
        return true;
    }

    public Long getId() {
        return id;
    }

    public Long getMemberId() {
        return memberId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public List<OrderLine> getLines() {
        return List.copyOf(lines);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
