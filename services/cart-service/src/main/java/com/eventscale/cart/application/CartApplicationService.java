package com.eventscale.cart.application;

import com.eventscale.cart.dto.CartItemAddRequest;
import com.eventscale.cart.dto.CartResponse;
import com.eventscale.cart.entity.Cart;
import com.eventscale.cart.repository.CartRepository;
import com.eventscale.cart.service.ProductClient;
import com.eventscale.common.web.ConflictException;
import com.eventscale.common.web.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartApplicationService {
    private final CartRepository cartRepository;
    private final ProductClient productClient;
    private final CartCommandService cartCommandService;

    @CacheEvict(cacheNames = "carts", key = "#request.memberId()")
    public CartResponse addItem(CartItemAddRequest request) {
        ProductClient.ProductSnapshot product = productClient.get(request.productId());
        if (product.stock() < request.quantity()) {
            throw new ConflictException("장바구니 수량보다 현재 상품 재고가 부족합니다.");
        }

        return cartCommandService.addItem(request, product);
    }

    @Cacheable(cacheNames = "carts", key = "#memberId")
    @Transactional(readOnly = true)
    public CartResponse getByMember(Long memberId) {
        return cartRepository.findByMemberId(memberId)
                .map(CartResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("장바구니를 찾을 수 없습니다. memberId=" + memberId));
    }
}
