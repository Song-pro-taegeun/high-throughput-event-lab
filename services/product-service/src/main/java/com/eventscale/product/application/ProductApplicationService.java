package com.eventscale.product.application;

import com.eventscale.common.event.EventTopics;
import com.eventscale.common.event.ProductCreatedEvent;
import com.eventscale.common.web.ResourceNotFoundException;
import com.eventscale.product.dto.ProductCreateRequest;
import com.eventscale.product.dto.ProductResponse;
import com.eventscale.product.dto.ProductSearchCondition;
import com.eventscale.product.entity.Product;
import com.eventscale.product.outbox.OutboxService;
import com.eventscale.product.repository.ProductQueryRepository;
import com.eventscale.product.repository.ProductRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductApplicationService {
    private final ProductRepository productRepository;
    private final ProductQueryRepository productQueryRepository;
    private final OutboxService outboxService;

    @Transactional
    public ProductResponse create(ProductCreateRequest request) {
        Product product = productRepository.save(new Product(request.name(), request.price(), request.stock()));
        outboxService.append(
                EventTopics.PRODUCT_CREATED,
                product.getId().toString(),
                ProductCreatedEvent.class.getSimpleName(),
                new ProductCreatedEvent(product.getId(), product.getName(), product.getPrice(), product.getStock())
        );
        return ProductResponse.from(product);
    }

    @Cacheable(cacheNames = "products", key = "#id")
    @Transactional(readOnly = true)
    public ProductResponse get(Long id) {
        return productRepository.findById(id)
                .map(ProductResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("상품을 찾을 수 없습니다: " + id));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> search(ProductSearchCondition condition, int limit) {
        return productQueryRepository.search(condition, limit).stream()
                .map(ProductResponse::from)
                .toList();
    }
}
