package com.eventscale.order.application;

import com.eventscale.common.web.ConflictException;
import com.eventscale.order.dto.OrderCreateRequest;
import com.eventscale.order.dto.OrderResponse;
import com.eventscale.order.service.CartClient;
import com.eventscale.order.service.MemberClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderApplicationService {
    private final MemberClient memberClient;
    private final CartClient cartClient;
    private final OrderCommandService orderCommandService;

    public OrderResponse place(OrderCreateRequest request) {
        MemberClient.MemberSnapshot member = memberClient.get(request.memberId());
        if (member == null) {
            throw new ConflictException("주문 회원을 확인할 수 없습니다.");
        }
        CartClient.CartSnapshot cart = cartClient.getByMember(request.memberId());
        if (cart == null || cart.items() == null || cart.items().isEmpty()) {
            throw new ConflictException("장바구니가 비어 있습니다.");
        }
        return orderCommandService.createPending(member.id(), cart);
    }
}
