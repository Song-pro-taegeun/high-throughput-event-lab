package com.eventscale.product.dto;

import java.math.BigDecimal;

public record ProductSearchCondition(String name, BigDecimal minPrice, BigDecimal maxPrice) {
}
