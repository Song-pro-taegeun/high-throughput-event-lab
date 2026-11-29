package com.eventscale.cart.service;

import com.eventscale.common.web.ResourceNotFoundException;
import java.math.BigDecimal;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class ProductClient {
    private final WebClient webClient;

    public ProductClient(WebClient.Builder builder, @Value("${app.product-service-url}") String baseUrl) {
        this.webClient = builder.baseUrl(baseUrl).build();
    }

    public ProductSnapshot get(Long productId) {
        ProductSnapshot snapshot = webClient.get()
                .uri("/api/v1/products/{id}", productId)
                .retrieve()
                .bodyToMono(ProductSnapshot.class)
                .block(Duration.ofSeconds(3));
        if (snapshot == null) {
            throw new ResourceNotFoundException("상품 서비스에서 상품을 조회할 수 없습니다: " + productId);
        }
        return snapshot;
    }

    public record ProductSnapshot(Long id, String name, BigDecimal price, long stock) {
    }
}
