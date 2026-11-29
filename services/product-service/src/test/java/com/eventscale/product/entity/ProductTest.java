package com.eventscale.product.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.eventscale.common.web.ConflictException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ProductTest {

    @Test
    void 재고를_차감한다() {
        Product product = new Product("카프카 실전", new BigDecimal("35000"), 10);

        product.decreaseStock(3);

        assertThat(product.getStock()).isEqualTo(7);
    }

    @Test
    void 재고보다_많이_예약하면_실패한다() {
        Product product = new Product("카프카 실전", new BigDecimal("35000"), 2);

        assertThatThrownBy(() -> product.decreaseStock(3))
                .isInstanceOf(ConflictException.class);
        assertThat(product.getStock()).isEqualTo(2);
    }
}
