package com.yazidsphere.events;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public final class CommerceEvents {
    private CommerceEvents() {}
    public record OrderLine(UUID productId, String sku, String name, BigDecimal unitPrice, int quantity) {}
    public record OrderCreated(UUID orderId, UUID customerId, BigDecimal total, String currency, String paymentToken, List<OrderLine> items) {}
    public record InventoryReserved(UUID orderId, UUID reservationId) {}
    public record InventoryReservationFailed(UUID orderId, String reason) {}
    public record PaymentSucceeded(UUID orderId, UUID paymentId) {}
    public record PaymentFailed(UUID orderId, String reason) {}
    public record OrderConfirmed(UUID orderId, UUID customerId, BigDecimal total, String currency) {}
}
