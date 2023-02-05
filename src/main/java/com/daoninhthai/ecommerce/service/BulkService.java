package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.entity.Product;
import com.daoninhthai.ecommerce.exception.BadRequestException;
import com.daoninhthai.ecommerce.repository.CategoryRepository;
import com.daoninhthai.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class BulkService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Transactional
    public int importProductsFromCsv(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("CSV file is empty");
        }

        List<Product> products = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new BadRequestException("CSV file has no header");
            }

            String line;
            int lineNum = 1;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                try {
                    String[] fields = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                    if (fields.length < 5) {
                        log.warn("Skipping line {}: insufficient fields", lineNum);
                        continue;
                    }

                    Product product = Product.builder()
                            .name(fields[0].trim().replace("\"", ""))
                            .description(fields.length > 1 ? fields[1].trim().replace("\"", "") : "")
                            .price(new BigDecimal(fields[2].trim()))
                            .sku(fields[3].trim())
                            .stock(Integer.parseInt(fields[4].trim()))
                            .active(true)
                            .build();

                    products.add(product);
                } catch (Exception e) {
                    log.warn("Error parsing line {}: {}", lineNum, e.getMessage());
                }
            }
        } catch (Exception e) {
            throw new BadRequestException("Failed to parse CSV: " + e.getMessage());
        }

        List<Product> saved = productRepository.saveAll(products);
        log.info("Imported {} products from CSV", saved.size());
        return saved.size();
    }

    @Transactional
    public int bulkUpdatePrices(Map<Long, BigDecimal> priceUpdates) {
        int updated = 0;
        for (Map.Entry<Long, BigDecimal> entry : priceUpdates.entrySet()) {
            productRepository.findById(entry.getKey()).ifPresent(product -> {
                product.setPrice(entry.getValue());
                productRepository.save(product);
            });
            updated++;
        }
        log.info("Bulk updated prices for {} products", updated);
        return updated;
    }

    @Transactional
    public int bulkUpdateStock(Map<Long, Integer> stockUpdates) {
        int updated = 0;
        for (Map.Entry<Long, Integer> entry : stockUpdates.entrySet()) {
            productRepository.findById(entry.getKey()).ifPresent(product -> {
                product.setStock(entry.getValue());
                productRepository.save(product);
            });
            updated++;
        }
        log.info("Bulk updated stock for {} products", updated);
        return updated;
    }
}
