package com.eventscale.common.event;

public record OrderRejectedEvent(Long orderId, Long memberId, String reason) {
}
