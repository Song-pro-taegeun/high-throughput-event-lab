package com.eventscale.product.controller;

import com.eventscale.product.application.ProductApplicationService;
import com.eventscale.product.dto.ProductCreateRequest;
import com.eventscale.product.dto.ProductResponse;
import com.eventscale.product.dto.ProductSearchCondition;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductApplicationService productApplicationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "상품 등록")
    ProductResponse create(@Valid @RequestBody ProductCreateRequest request) {
        return productApplicationService.create(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "상품 단건 조회", description = "Redis 캐시를 사용합니다.")
    ProductResponse get(@PathVariable Long id) {
        return productApplicationService.get(id);
    }

    @GetMapping
    @Operation(summary = "상품 조건 조회", description = "QueryDSL 동적 쿼리를 사용합니다.")
    List<ProductResponse> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "20") int limit
    ) {
        return productApplicationService.search(new ProductSearchCondition(name, minPrice, maxPrice), limit);
    }
}
