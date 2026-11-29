package com.eventscale.cart.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "carts")
public class Cart {
    /** 장바구니 테이블의 내부 식별자입니다. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 이 장바구니를 소유한 회원 ID입니다. 회원당 하나의 장바구니만 허용합니다. */
    @Column(name = "member_id", nullable = false, unique = true)
    private Long memberId;

    /** 장바구니에 담긴 상품 목록입니다. Cart가 생명주기와 삭제를 함께 관리합니다. */
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();

    /** 장바구니가 최초 생성된 시각입니다. */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /** 상품 추가나 비우기로 장바구니가 마지막 변경된 시각입니다. */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Cart() {
    }

    public Cart(Long memberId) {
        this.memberId = memberId;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public void addItem(Long productId, String productName, BigDecimal unitPrice, int quantity) {
        items.stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst()
                .ifPresentOrElse(
                        item -> item.increase(quantity),
                        () -> items.add(new CartItem(this, productId, productName, unitPrice, quantity))
                );
        updatedAt = LocalDateTime.now();
    }

    public void clear() {
        items.clear();
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getMemberId() {
        return memberId;
    }

    public List<CartItem> getItems() {
        return List.copyOf(items);
    }
}
