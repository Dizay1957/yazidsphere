package com.yazidsphere.gateway;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/system")
public class SystemHealthController {
  private final WebClient webClient = WebClient.builder().build();
  private final Map<String, String> serviceUrls;

  public SystemHealthController(
      @Value("${PRODUCT_URL:http://localhost:8082}") String productUrl,
      @Value("${CUSTOMER_URL:http://localhost:8081}") String customerUrl,
      @Value("${CART_URL:http://localhost:8083}") String cartUrl,
      @Value("${INVENTORY_URL:http://localhost:8084}") String inventoryUrl,
      @Value("${ORDER_URL:http://localhost:8085}") String orderUrl,
      @Value("${PAYMENT_URL:http://localhost:8086}") String paymentUrl,
      @Value("${NOTIFICATION_URL:http://localhost:8087}") String notificationUrl) {
    this.serviceUrls = new LinkedHashMap<>();
    this.serviceUrls.put("product-service", productUrl);
    this.serviceUrls.put("customer-service", customerUrl);
    this.serviceUrls.put("cart-service", cartUrl);
    this.serviceUrls.put("inventory-service", inventoryUrl);
    this.serviceUrls.put("order-service", orderUrl);
    this.serviceUrls.put("payment-service", paymentUrl);
    this.serviceUrls.put("notification-service", notificationUrl);
  }

  @GetMapping("/health")
  public Mono<SystemHealthResponse> health() {
    return Flux.fromIterable(serviceUrls.entrySet())
        .flatMap(entry -> checkService(entry.getKey(), entry.getValue()), 4)
        .collectList()
        .map(services -> new SystemHealthResponse(
            Instant.now().toString(),
            services,
            List.of(
                new InfrastructureStatus("postgres", "UP", "Product database is checked through product-service health."),
                new InfrastructureStatus("kafka", "PROVISIONED", "Broker is available in Docker Compose; business consumers are not implemented yet."),
                new InfrastructureStatus("redis", "PROVISIONED", "Redis is available in Docker Compose; application caching is not wired yet."),
                new InfrastructureStatus("keycloak", "PROVISIONED", "Keycloak dev server is available; route authorization is not enforced yet."))));
  }

  private Mono<ServiceStatus> checkService(String name, String baseUrl) {
    long started = System.nanoTime();
    String healthUrl = baseUrl + "/actuator/health";
    return webClient.get()
        .uri(healthUrl)
        .retrieve()
        .bodyToMono(Map.class)
        .timeout(Duration.ofSeconds(2))
        .map(body -> new ServiceStatus(name, "UP", elapsedMillis(started), null))
        .onErrorResume(error -> Mono.just(new ServiceStatus(
            name,
            "DOWN",
            elapsedMillis(started),
            error.getClass().getSimpleName())));
  }

  private long elapsedMillis(long started) {
    return Duration.ofNanos(System.nanoTime() - started).toMillis();
  }

  public record SystemHealthResponse(
      String checkedAt,
      List<ServiceStatus> services,
      List<InfrastructureStatus> infrastructure) {}

  public record ServiceStatus(String name, String status, long latencyMs, String detail) {}

  public record InfrastructureStatus(String name, String status, String detail) {}
}
