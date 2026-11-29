package com.eventscale.order.dto;

import jakarta.validation.constraints.NotNull;

public record OrderCreateRequest(@NotNull Long memberId) {
}
