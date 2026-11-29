package com.eventscale.order.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class CartClient {
    private final WebClient webClient;

    public CartClient(WebClient.Builder builder, @Value("${app.cart-service-url}") String baseUrl) {
        this.webClient = builder.baseUrl(baseUrl).build();
    }

    public CartSnapshot getByMember(Long memberId) {
        return webClient.get()
                .uri("/api/v1/carts/members/{memberId}", memberId)
                .retrieve()
                .bodyToMono(CartSnapshot.class)
                .block(Duration.ofSeconds(3));
    }

    public record CartSnapshot(Long cartId, Long memberId, List<Item> items, BigDecimal totalAmount) {
        public record Item(Long productId, String productName, BigDecimal unitPrice, int quantity) {
        }
    }
}
