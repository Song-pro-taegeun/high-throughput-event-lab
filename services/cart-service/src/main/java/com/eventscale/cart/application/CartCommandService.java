package com.eventscale.cart.application;

import com.eventscale.cart.dto.CartItemAddRequest;
import com.eventscale.cart.dto.CartResponse;
import com.eventscale.cart.entity.Cart;
import com.eventscale.cart.outbox.OutboxService;
import com.eventscale.cart.repository.CartRepository;
import com.eventscale.cart.service.ProductClient;
import com.eventscale.common.event.CartItemAddedEvent;
import com.eventscale.common.event.EventTopics;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartCommandService {
    private final CartRepository cartRepository;
    private final OutboxService outboxService;

    @Transactional
    public CartResponse addItem(CartItemAddRequest request, ProductClient.ProductSnapshot product) {
        Cart cart = cartRepository.findByMemberIdForUpdate(request.memberId())
                .orElseGet(() -> cartRepository.save(new Cart(request.memberId())));
        cart.addItem(product.id(), product.name(), product.price(), request.quantity());

        outboxService.append(
                EventTopics.CART_ITEM_ADDED,
                cart.getId().toString(),
                CartItemAddedEvent.class.getSimpleName(),
                new CartItemAddedEvent(cart.getId(), cart.getMemberId(), product.id(), request.quantity())
        );
        return CartResponse.from(cart);
    }
}
