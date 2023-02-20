package com.daoninhthai.ecommerce.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {

    @Bean
    public Counter orderCounter(MeterRegistry registry) {
        return Counter.builder("ecommerce.orders.total")
                .description("Total number of orders placed")
                .register(registry);
    }

    @Bean
    public Counter productViewCounter(MeterRegistry registry) {
        return Counter.builder("ecommerce.products.views")
                .description("Total product page views")
                .register(registry);
    }
}
