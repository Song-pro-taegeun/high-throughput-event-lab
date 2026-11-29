package com.eventscale.common.event;

public record CartItemAddedEvent(Long cartId, Long memberId, Long productId, int quantity) {
}
