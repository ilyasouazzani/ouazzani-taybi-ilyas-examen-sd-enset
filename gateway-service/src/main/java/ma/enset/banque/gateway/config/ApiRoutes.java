package ma.enset.banque.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApiRoutes {
    @Bean
    RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("beneficiaries", route -> route.path("/api/beneficiaires", "/api/beneficiaires/**")
                        .uri("lb://beneficiary-service"))
                .route("transfers", route -> route.path("/api/virements", "/api/virements/**")
                        .uri("lb://transfer-service"))
                .route("chat", route -> route.path("/api/chat").uri("lb://chat-bot-service"))
                .build();
    }
}
