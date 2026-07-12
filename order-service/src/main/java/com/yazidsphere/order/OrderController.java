package com.yazidsphere.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
  private final Map<UUID, OrderView> orders = new ConcurrentHashMap<>();

  @PostMapping
  public ResponseEntity<OrderView> create(@RequestBody CreateOrder request) {
    if (request == null || request.items() == null || request.items().isEmpty()) {
      throw new IllegalArgumentException("Order requires at least one item");
    }

    var lines = request.items().stream().map(Line::normalised).toList();
    var subtotal = lines.stream()
        .map(i -> i.unitPrice().multiply(BigDecimal.valueOf(i.quantity())))
        .reduce(BigDecimal.ZERO, BigDecimal::add);
    var id = UUID.randomUUID();
    var order = new OrderView(id, "YS-" + Instant.now().toEpochMilli(),
        request.customerId() == null ? UUID.fromString("00000000-0000-0000-0000-000000000001") : request.customerId(),
        "CONFIRMED", subtotal, subtotal, "USD", Instant.now(), lines);
    orders.put(id, order);
    return ResponseEntity.status(201).body(order);
  }

  @GetMapping("/{id}")
  OrderView one(@PathVariable UUID id) {
    return Optional.ofNullable(orders.get(id)).orElseThrow();
  }

  @GetMapping
  Collection<OrderView> all() {
    return orders.values();
  }

  public record Line(String productId, String sku, String name, BigDecimal unitPrice, int quantity) {
    Line normalised() {
      var cleanPrice = unitPrice == null || unitPrice.signum() <= 0 ? BigDecimal.ZERO : unitPrice;
      var cleanQuantity = quantity <= 0 ? 1 : quantity;
      var cleanName = name == null || name.isBlank() ? "YazidSphere item" : name;
      var cleanSku = sku == null || sku.isBlank() ? "YS-ITEM" : sku;
      return new Line(productId, cleanSku, cleanName, cleanPrice, cleanQuantity);
    }
  }

  public record CreateOrder(UUID customerId, String paymentToken, List<Line> items) {}

  public record OrderView(UUID id, String orderNumber, UUID customerId, String status, BigDecimal subtotal,
      BigDecimal total, String currency, Instant createdAt, List<Line> items) {}
}
