package com.eventscale.product.repository;

import com.eventscale.product.dto.ProductSearchCondition;
import com.eventscale.product.entity.Product;
import com.eventscale.product.entity.QProduct;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ProductQueryRepository {
    private final JPAQueryFactory queryFactory;

    public List<Product> search(ProductSearchCondition condition, int limit) {
        QProduct product = QProduct.product;
        BooleanBuilder where = new BooleanBuilder();

        if (condition.name() != null && !condition.name().isBlank()) {
            where.and(product.name.containsIgnoreCase(condition.name()));
        }
        if (condition.minPrice() != null) {
            where.and(product.price.goe(condition.minPrice()));
        }
        if (condition.maxPrice() != null) {
            where.and(product.price.loe(condition.maxPrice()));
        }

        return queryFactory.selectFrom(product)
                .where(where)
                .orderBy(product.id.desc())
                .limit(Math.min(Math.max(limit, 1), 100))
                .fetch();
    }
}
