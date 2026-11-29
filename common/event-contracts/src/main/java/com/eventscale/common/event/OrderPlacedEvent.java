package com.eventscale.common.event;

import java.math.BigDecimal;
import java.util.List;

public record OrderPlacedEvent(
        Long orderId,
        Long memberId,
        BigDecimal totalAmount,
        List<OrderLinePayload> lines
) {
    public record OrderLinePayload(Long productId, String productName, int quantity, BigDecimal unitPrice) {
    }
}
