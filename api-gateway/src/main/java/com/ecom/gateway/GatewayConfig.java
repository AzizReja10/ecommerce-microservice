package com.ecom.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class GatewayConfig {

    @Value("${app.user-service.url:http://localhost:8081}")
    private String userServiceUrl;

    @Value("${app.product-service.url:http://localhost:8082}")
    private String productServiceUrl;

    @Value("${app.cart-service.url:http://localhost:8083}")
    private String cartServiceUrl;

    @Value("${app.order-service.url:http://localhost:8084}")
    private String orderServiceUrl;

    @Bean
    public RouterFunction<ServerResponse> userServiceRoute() {
        return GatewayRouterFunctions.route("user-service")
                .route(RequestPredicates.path("/api/**"), HandlerFunctions.http())
                .before(BeforeFilterFunctions.uri(userServiceUrl))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> productServiceRoute() {
        return GatewayRouterFunctions.route("product-service")
                .route(RequestPredicates.path("/products/**"), HandlerFunctions.http())
                .before(BeforeFilterFunctions.uri(productServiceUrl))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> cartServiceRoute() {
        return GatewayRouterFunctions.route("cart-service")
                .route(RequestPredicates.path("/cart/**"), HandlerFunctions.http())
                .before(BeforeFilterFunctions.uri(cartServiceUrl))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> orderServiceRoute() {
        return GatewayRouterFunctions.route("order-service")
                .route(RequestPredicates.path("/orders/**"), HandlerFunctions.http())
                .before(BeforeFilterFunctions.uri(orderServiceUrl))
                .build();
    }
}