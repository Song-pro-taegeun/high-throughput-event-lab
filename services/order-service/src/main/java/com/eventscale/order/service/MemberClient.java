package com.eventscale.order.service;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class MemberClient {
    private final WebClient webClient;

    public MemberClient(WebClient.Builder builder, @Value("${app.member-service-url}") String baseUrl) {
        this.webClient = builder.baseUrl(baseUrl).build();
    }

    public MemberSnapshot get(Long memberId) {
        return webClient.get()
                .uri("/api/v1/members/{id}", memberId)
                .retrieve()
                .bodyToMono(MemberSnapshot.class)
                .block(Duration.ofSeconds(3));
    }

    public record MemberSnapshot(Long id, String email, String name) {
    }
}
