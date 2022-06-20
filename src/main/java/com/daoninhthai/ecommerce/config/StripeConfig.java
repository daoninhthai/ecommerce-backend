package com.daoninhthai.ecommerce.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class StripeConfig {

    @Value("${app.stripe.secret-key}")
    private String stripeSecretKey;

    @Bean
    public WebClient stripeWebClient() {
        return WebClient.builder()
                .baseUrl("https://api.stripe.com/v1")
                .defaultHeader("Authorization", "Bearer " + stripeSecretKey)
                .defaultHeader("Content-Type", "application/x-www-form-urlencoded")
                .build();
    }
}
