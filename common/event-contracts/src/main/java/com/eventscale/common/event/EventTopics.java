package com.eventscale.common.event;

public final class EventTopics {
    public static final String MEMBER_REGISTERED = "member.registered.v1";
    public static final String PRODUCT_CREATED = "product.created.v1";
    public static final String CART_ITEM_ADDED = "cart.item-added.v1";
    public static final String ORDER_PLACED = "order.placed.v1";
    public static final String INVENTORY_RESERVED = "inventory.reserved.v1";
    public static final String INVENTORY_REJECTED = "inventory.rejected.v1";
    public static final String ORDER_CONFIRMED = "order.confirmed.v1";
    public static final String ORDER_REJECTED = "order.rejected.v1";
    public static final String DLT_SUFFIX = ".DLT";

    private EventTopics() {
    }
}
