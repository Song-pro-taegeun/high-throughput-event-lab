package com.eventscale.cart.controller;

import com.eventscale.cart.application.CartApplicationService;
import com.eventscale.cart.dto.CartItemAddRequest;
import com.eventscale.cart.dto.CartResponse;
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
@RequestMapping("/api/v1/carts")
@RequiredArgsConstructor
public class CartController {
    private final CartApplicationService cartApplicationService;

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "장바구니 상품 추가", description = "WebClient로 상품의 현재 가격과 재고를 조회합니다.")
    CartResponse addItem(@Valid @RequestBody CartItemAddRequest request) {
        return cartApplicationService.addItem(request);
    }

    @GetMapping("/members/{memberId}")
    @Operation(summary = "회원 장바구니 조회")
    CartResponse get(@PathVariable Long memberId) {
        return cartApplicationService.getByMember(memberId);
    }
}
