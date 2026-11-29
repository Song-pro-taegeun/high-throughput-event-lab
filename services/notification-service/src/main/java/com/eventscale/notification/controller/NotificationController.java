package com.eventscale.notification.controller;

import com.eventscale.notification.application.NotificationQueryService;
import com.eventscale.notification.dto.NotificationResponse;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationQueryService notificationQueryService;

    @GetMapping("/members/{memberId}")
    @Operation(summary = "회원 알림 조회")
    List<NotificationResponse> getByMember(@PathVariable Long memberId) {
        return notificationQueryService.getByMember(memberId);
    }
}
