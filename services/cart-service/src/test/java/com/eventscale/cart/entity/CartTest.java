package com.eventscale.cart.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CartTest {

    @Test
    void 같은_상품을_추가하면_수량을_합친다() {
        Cart cart = new Cart(1L);

        cart.addItem(10L, "상품", new BigDecimal("1000"), 2);
        cart.addItem(10L, "상품", new BigDecimal("1000"), 3);

        assertThat(cart.getItems()).hasSize(1);
        assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(5);
    }
}
