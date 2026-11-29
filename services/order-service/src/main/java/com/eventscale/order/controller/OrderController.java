package com.eventscale.order.controller;

import com.eventscale.order.application.OrderApplicationService;
import com.eventscale.order.application.OrderCommandService;
import com.eventscale.order.dto.OrderCreateRequest;
import com.eventscale.order.dto.OrderResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderApplicationService orderApplicationService;
    private final OrderCommandService orderCommandService;

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "주문 접수", description = "PENDING 주문을 생성하고 Kafka choreography를 시작합니다.")
    OrderResponse place(@Valid @RequestBody OrderCreateRequest request) {
        return orderApplicationService.place(request);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "주문 조회")
    OrderResponse get(@PathVariable Long orderId) {
        return orderCommandService.get(orderId);
    }
}
