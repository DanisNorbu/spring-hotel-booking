package springhw.gateway.tracing;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Ensures every request has X-Request-Id and propagates it downstream.
 */
@Component
public class RequestIdFilter implements GlobalFilter, Ordered {

  public static final String HEADER = "X-Request-Id";

  private static final Logger log = LoggerFactory.getLogger(RequestIdFilter.class);

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {
    String requestId = exchange.getRequest().getHeaders().getFirst(HEADER);
    if (requestId == null || requestId.isBlank()) {
      requestId = UUID.randomUUID().toString();
    }

    exchange.getResponse().getHeaders().set(HEADER, requestId);

    ServerHttpRequest mutated = exchange.getRequest().mutate()
        .header(HEADER, requestId)
        .build();

    ServerWebExchange ex2 = exchange.mutate().request(mutated).build();

    final String rid = requestId;
    return chain.filter(ex2)
        .doOnSuccess(v -> log.info("requestId={} {} {} -> {}", rid,
            exchange.getRequest().getMethod(),
            exchange.getRequest().getURI().getPath(),
            exchange.getResponse().getStatusCode()))
        .doOnError(err -> log.warn("requestId={} {} {} -> error={}", rid,
            exchange.getRequest().getMethod(),
            exchange.getRequest().getURI().getPath(),
            err.getMessage()));
  }

  @Override
  public int getOrder() {
    return -1; // run early
  }
}
