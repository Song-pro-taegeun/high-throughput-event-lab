package com.eventscale.order.application;

import com.eventscale.common.event.EventTopics;
import com.eventscale.common.event.OrderPlacedEvent;
import com.eventscale.common.web.ResourceNotFoundException;
import com.eventscale.order.dto.OrderResponse;
import com.eventscale.order.entity.PurchaseOrder;
import com.eventscale.order.outbox.OutboxService;
import com.eventscale.order.repository.OrderRepository;
import com.eventscale.order.service.CartClient;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderCommandService {
    private final OrderRepository orderRepository;
    private final OutboxService outboxService;

    @Transactional
    public OrderResponse createPending(Long memberId, CartClient.CartSnapshot cart) {
        PurchaseOrder order = new PurchaseOrder(memberId);
        cart.items().forEach(item -> order.addLine(
                item.productId(), item.productName(), item.unitPrice(), item.quantity()
        ));
        orderRepository.save(order);

        List<OrderPlacedEvent.OrderLinePayload> lines = order.getLines().stream()
                .map(line -> new OrderPlacedEvent.OrderLinePayload(
                        line.getProductId(), line.getProductName(), line.getQuantity(), line.getUnitPrice()
                ))
                .toList();
        outboxService.append(
                EventTopics.ORDER_PLACED,
                order.getId().toString(),
                OrderPlacedEvent.class.getSimpleName(),
                new OrderPlacedEvent(order.getId(), memberId, order.getTotalAmount(), lines)
        );
        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse get(Long orderId) {
        return orderRepository.findById(orderId)
                .map(OrderResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("주문을 찾을 수 없습니다: " + orderId));
    }
}
