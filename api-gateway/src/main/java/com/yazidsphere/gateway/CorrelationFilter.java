package com.yazidsphere.gateway;
import java.util.UUID;
import org.springframework.cloud.gateway.filter.*;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
@Component public class CorrelationFilter implements GlobalFilter, Ordered {
 public Mono<Void> filter(org.springframework.web.server.ServerWebExchange exchange, GatewayFilterChain chain){
  var incoming=exchange.getRequest().getHeaders().getFirst("X-Correlation-ID"); var id=incoming==null?UUID.randomUUID().toString():incoming;
  var request=exchange.getRequest().mutate().header("X-Correlation-ID",id).build(); exchange.getResponse().getHeaders().set("X-Correlation-ID",id);
  return chain.filter(exchange.mutate().request(request).build()); }
 public int getOrder(){return -100;}
}
