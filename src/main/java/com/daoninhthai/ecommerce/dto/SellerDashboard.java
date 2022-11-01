package com.daoninhthai.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SellerDashboard {

    private BigDecimal totalSales;
    private long totalOrders;
    private double avgRating;
    private int totalProducts;
    private List<ProductDTO> topProducts;
}
