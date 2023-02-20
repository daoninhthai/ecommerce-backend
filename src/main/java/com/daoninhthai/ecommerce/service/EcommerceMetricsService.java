package com.daoninhthai.ecommerce.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicReference;

@Service
@Slf4j
public class EcommerceMetricsService {

    private final Counter orderCounter;
    private final Counter productViewCounter;
    private final Counter revenueCounter;
    private final Timer orderProcessingTimer;
    private final AtomicReference<BigDecimal> totalRevenue = new AtomicReference<>(BigDecimal.ZERO);

    public EcommerceMetricsService(MeterRegistry registry) {
        this.orderCounter = Counter.builder("ecommerce.orders.total")
                .description("Total number of orders")
                .register(registry);

        this.productViewCounter = Counter.builder("ecommerce.products.views.total")
                .description("Total product page views")
                .register(registry);

        this.revenueCounter = Counter.builder("ecommerce.revenue.total")
                .description("Total revenue in cents")
                .register(registry);

        this.orderProcessingTimer = Timer.builder("ecommerce.orders.processing.time")
                .description("Order processing time")
                .register(registry);

        registry.gauge("ecommerce.revenue.current", totalRevenue, ref -> ref.get().doubleValue());
    }

    public void recordOrder(BigDecimal amount) {
        orderCounter.increment();
        revenueCounter.increment(amount.doubleValue());
        totalRevenue.updateAndGet(current -> current.add(amount));
        log.debug("Recorded order with amount: {}", amount);
    }

    public void recordRevenue(BigDecimal amount) {
        revenueCounter.increment(amount.doubleValue());
        totalRevenue.updateAndGet(current -> current.add(amount));
    }

    public void recordProductView() {
        productViewCounter.increment();
    }

    public Timer.Sample startOrderTimer() {
        return Timer.start();
    }

    public void stopOrderTimer(Timer.Sample sample) {
        sample.stop(orderProcessingTimer);
    }
}
