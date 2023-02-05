package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.entity.Order;
import com.daoninhthai.ecommerce.entity.OrderItem;
import com.daoninhthai.ecommerce.entity.Product;
import com.daoninhthai.ecommerce.repository.OrderRepository;
import com.daoninhthai.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.StringWriter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExportService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Transactional(readOnly = true)
    public String exportProductsToCsv() {
        List<Product> products = productRepository.findAll();

        StringWriter writer = new StringWriter();
        writer.write("id,name,description,price,compareAtPrice,sku,stock,category,active,averageRating,reviewCount,createdAt\n");

        for (Product p : products) {
            writer.write(String.format("%d,\"%s\",\"%s\",%s,%s,%s,%d,\"%s\",%b,%s,%d,%s\n",
                    p.getId(),
                    escapeCsv(p.getName()),
                    escapeCsv(p.getDescription() != null ? p.getDescription() : ""),
                    p.getPrice(),
                    p.getCompareAtPrice() != null ? p.getCompareAtPrice() : "",
                    p.getSku(),
                    p.getStock(),
                    p.getCategory() != null ? p.getCategory().getName() : "",
                    p.isActive(),
                    p.getAverageRating(),
                    p.getReviewCount(),
                    p.getCreatedAt()
            ));
        }

        log.info("Exported {} products to CSV", products.size());
        return writer.toString();
    }

    @Transactional(readOnly = true)
    public String exportOrdersToCsv() {
        List<Order> orders = orderRepository.findAll();

        StringWriter writer = new StringWriter();
        writer.write("orderId,userId,userName,totalAmount,status,paymentMethod,itemCount,createdAt\n");

        for (Order o : orders) {
            int itemCount = o.getItems() != null ? o.getItems().stream()
                    .mapToInt(OrderItem::getQuantity).sum() : 0;

            writer.write(String.format("%d,%d,\"%s\",%s,%s,\"%s\",%d,%s\n",
                    o.getId(),
                    o.getUser().getId(),
                    escapeCsv(o.getUser().getFullName() != null ? o.getUser().getFullName() : ""),
                    o.getTotalAmount(),
                    o.getStatus(),
                    o.getPaymentMethod() != null ? o.getPaymentMethod() : "",
                    itemCount,
                    o.getCreatedAt()
            ));
        }

        log.info("Exported {} orders to CSV", orders.size());
        return writer.toString();
    }

    private String escapeCsv(String value) {
        return value.replace("\"", "\"\"");
    }
}
