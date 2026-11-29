package com.eventscale.common.event;

import java.math.BigDecimal;

public record OrderConfirmedEvent(Long orderId, Long memberId, BigDecimal totalAmount) {
}
