package com.eventscale.cart.dto;

import com.eventscale.cart.entity.Cart;
import com.eventscale.cart.entity.CartItem;
import java.math.BigDecimal;
import java.util.List;

public record CartResponse(Long cartId, Long memberId, List<Item> items, BigDecimal totalAmount) {
    public static CartResponse from(Cart cart) {
        List<Item> items = cart.getItems().stream().map(Item::from).toList();
        BigDecimal total = items.stream()
                .map(item -> item.unitPrice().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(cart.getId(), cart.getMemberId(), items, total);
    }

    public record Item(Long productId, String productName, BigDecimal unitPrice, int quantity) {
        static Item from(CartItem item) {
            return new Item(item.getProductId(), item.getProductName(), item.getUnitPrice(), item.getQuantity());
        }
    }
}
