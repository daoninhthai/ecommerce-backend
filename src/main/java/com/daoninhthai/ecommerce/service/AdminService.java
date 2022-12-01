package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.dto.AdminDashboardDTO;
import com.daoninhthai.ecommerce.dto.ProductDTO;
import com.daoninhthai.ecommerce.entity.OrderStatus;
import com.daoninhthai.ecommerce.repository.OrderRepository;
import com.daoninhthai.ecommerce.repository.ProductRepository;
import com.daoninhthai.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ProductService productService;

    @Transactional(readOnly = true)
    public AdminDashboardDTO getDashboard() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        BigDecimal totalRevenue = orderRepository.sumRevenueBetween(
                LocalDateTime.of(2020, 1, 1, 0, 0), LocalDateTime.now());
        long totalOrders = orderRepository.count();
        long totalUsers = userRepository.count();
        long totalProducts = productRepository.countActiveProducts();
        long pendingOrders = orderRepository.findByStatus(OrderStatus.PENDING).size();
        BigDecimal revenueToday = orderRepository.sumRevenueBetween(todayStart, todayEnd);
        long ordersToday = orderRepository.countOrdersBetween(todayStart, todayEnd);

        List<ProductDTO> topProducts = productRepository.findByFeaturedTrueAndActiveTrue()
                .stream()
                .limit(10)
                .map(productService::mapToDTO)
                .collect(Collectors.toList());

        return AdminDashboardDTO.builder()
                .totalRevenue(totalRevenue)
                .totalOrders(totalOrders)
                .totalUsers(totalUsers)
                .totalProducts(totalProducts)
                .pendingOrders(pendingOrders)
                .revenueToday(revenueToday)
                .ordersToday(ordersToday)
                .topProducts(topProducts)
                .revenueByCategory(new HashMap<>())
                .build();
    }

    @Transactional(readOnly = true)
    public AdminDashboardDTO.SalesReport getSalesReport(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);

        BigDecimal totalRevenue = orderRepository.sumRevenueBetween(start, end);
        long totalOrders = orderRepository.countOrdersBetween(start, end);

        BigDecimal averageOrderValue = totalOrders > 0
                ? totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        List<AdminDashboardDTO.DailyRevenue> dailyRevenues = new ArrayList<>();
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            LocalDateTime dayStart = current.atStartOfDay();
            LocalDateTime dayEnd = current.atTime(LocalTime.MAX);
            BigDecimal dayRevenue = orderRepository.sumRevenueBetween(dayStart, dayEnd);
            long dayOrders = orderRepository.countOrdersBetween(dayStart, dayEnd);
            dailyRevenues.add(AdminDashboardDTO.DailyRevenue.builder()
                    .date(current.toString())
                    .revenue(dayRevenue)
                    .orders(dayOrders)
                    .build());
            current = current.plusDays(1);
        }

        return AdminDashboardDTO.SalesReport.builder()
                .totalRevenue(totalRevenue)
                .totalOrders(totalOrders)
                .averageOrderValue(averageOrderValue)
                .dailyRevenues(dailyRevenues)
                .build();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getOrderStats() {
        Map<String, Object> stats = new HashMap<>();
        for (OrderStatus status : OrderStatus.values()) {
            stats.put(status.name(), orderRepository.findByStatus(status).size());
        }
        stats.put("total", orderRepository.count());
        return stats;
    }

    @Transactional(readOnly = true)
    public AdminDashboardDTO.UserGrowth getUserGrowth() {
        long totalUsers = userRepository.count();
        List<com.daoninhthai.ecommerce.entity.User> activeUsers = userRepository.findByActiveTrue();

        return AdminDashboardDTO.UserGrowth.builder()
                .totalUsers(totalUsers)
                .newUsersThisMonth(0)
                .activeUsers(activeUsers.size())
                .build();
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getTopProducts(int limit) {
        return productRepository.findByFeaturedTrueAndActiveTrue()
                .stream()
                .limit(limit)
                .map(productService::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Map<String, BigDecimal> getRevenueByCategory() {
        // Simplified implementation
        return new HashMap<>();
    }
}
