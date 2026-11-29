package com.eventscale.common.event;

public record MemberRegisteredEvent(Long memberId, String email, String name) {
}
