package com.eventscale.order.entity;

import static org.assertj.core.api.Assertions.assertThat;

import com.eventscale.order.domain.OrderStatus;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PurchaseOrderTest {

    @Test
    void 주문_금액을_계산하고_확정한다() {
        PurchaseOrder order = new PurchaseOrder(1L);
        order.addLine(10L, "상품", new BigDecimal("12000"), 3);

        boolean changed = order.confirm();

        assertThat(changed).isTrue();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("36000");
    }

    @Test
    void 이미_확정된_주문은_거절로_변경되지_않는다() {
        PurchaseOrder order = new PurchaseOrder(1L);
        order.confirm();

        boolean changed = order.reject("재고 부족");

        assertThat(changed).isFalse();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
    }
}
