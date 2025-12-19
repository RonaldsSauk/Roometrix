package be.kdg.programming3.int3t15.domain.Enums;

/**
 * @deprecated OrderItem now only supports products. Subscriptions are handled separately.
 * This enum is kept for backward compatibility and will be removed in a future version.
 */
@Deprecated
public enum OrderItemType {
    PRODUCT,
    SUBSCRIPTION
}
