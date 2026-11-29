package com.eventscale.common.event;

public record InventoryRejectedEvent(Long orderId, Long memberId, String reason) {
}
