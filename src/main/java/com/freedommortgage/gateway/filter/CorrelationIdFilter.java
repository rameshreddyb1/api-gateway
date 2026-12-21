package com.freedommortgage.gateway.filter;

import java.util.UUID;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class CorrelationIdFilter
        implements GlobalFilter, Ordered {

    private static final String CORRELATION_ID =
            "X-Correlation-Id";

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {

        String correlationId =
                exchange.getRequest()
                        .getHeaders()
                        .getFirst(CORRELATION_ID);

        if (correlationId == null ||
                correlationId.isBlank()) {

            correlationId = UUID.randomUUID().toString();
        }

        ServerWebExchange modifiedExchange =
                exchange.mutate()
                        .request(builder ->
                                builder.header(
                                        CORRELATION_ID,
                                        correlationId))
                        .build();

        return chain.filter(modifiedExchange)
                .then(Mono.fromRunnable(() -> {

                    exchange.getResponse()
                            .getHeaders()
                            .add(
                                    CORRELATION_ID,
                                    correlationId
                            );

                }));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}