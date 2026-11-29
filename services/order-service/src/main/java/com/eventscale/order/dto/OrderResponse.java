package com.eventscale.order.dto;

import com.eventscale.order.entity.OrderLine;
import com.eventscale.order.entity.PurchaseOrder;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        Long memberId,
        String status,
        String rejectionReason,
        BigDecimal totalAmount,
        List<Line> lines,
        LocalDateTime createdAt
) {
    public static OrderResponse from(PurchaseOrder order) {
        return new OrderResponse(
                order.getId(),
                order.getMemberId(),
                order.getStatus().name(),
                order.getRejectionReason(),
                order.getTotalAmount(),
                order.getLines().stream().map(Line::from).toList(),
                order.getCreatedAt()
        );
    }

    public record Line(Long productId, String productName, BigDecimal unitPrice, int quantity) {
        static Line from(OrderLine line) {
            return new Line(line.getProductId(), line.getProductName(), line.getUnitPrice(), line.getQuantity());
        }
    }
}
