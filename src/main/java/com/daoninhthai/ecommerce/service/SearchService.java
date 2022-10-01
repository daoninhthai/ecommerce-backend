package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.dto.ProductDTO;
import com.daoninhthai.ecommerce.entity.Product;
import com.daoninhthai.ecommerce.repository.ProductRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SearchService {

    private final EntityManager entityManager;
    private final ProductService productService;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public Page<ProductDTO> fullTextSearch(String query, Long categoryId,
                                           BigDecimal minPrice, BigDecimal maxPrice,
                                           Double minRating, String sortBy,
                                           Pageable pageable) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Product> cq = cb.createQuery(Product.class);
        Root<Product> root = cq.from(Product.class);

        List<Predicate> predicates = new ArrayList<>();

        // Only active products
        predicates.add(cb.isTrue(root.get("active")));

        // Full text search using LIKE
        if (query != null && !query.isBlank()) {
            String searchPattern = "%" + query.toLowerCase() + "%";
            Predicate namePredicate = cb.like(cb.lower(root.get("name")), searchPattern);
            Predicate descPredicate = cb.like(cb.lower(root.get("description")), searchPattern);
            predicates.add(cb.or(namePredicate, descPredicate));
        }

        // Filter by category
        if (categoryId != null) {
            predicates.add(cb.equal(root.get("category").get("id"), categoryId));
        }

        // Filter by price range
        if (minPrice != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
        }
        if (maxPrice != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
        }

        // Filter by rating
        if (minRating != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("averageRating"), minRating));
        }

        cq.where(predicates.toArray(new Predicate[0]));

        // Sorting
        if (sortBy != null) {
            switch (sortBy.toLowerCase()) {
                case "price_asc":
                    cq.orderBy(cb.asc(root.get("price")));
                    break;
                case "price_desc":
                    cq.orderBy(cb.desc(root.get("price")));
                    break;
                case "rating":
                    cq.orderBy(cb.desc(root.get("averageRating")));
                    break;
                case "newest":
                    cq.orderBy(cb.desc(root.get("createdAt")));
                    break;
                default:
                    cq.orderBy(cb.desc(root.get("createdAt")));
            }
        } else {
            cq.orderBy(cb.desc(root.get("createdAt")));
        }

        TypedQuery<Product> typedQuery = entityManager.createQuery(cq);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());

        List<Product> products = typedQuery.getResultList();

        // Count query
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Product> countRoot = countQuery.from(Product.class);
        List<Predicate> countPredicates = new ArrayList<>();
        countPredicates.add(cb.isTrue(countRoot.get("active")));
        if (query != null && !query.isBlank()) {
            String searchPattern = "%" + query.toLowerCase() + "%";
            countPredicates.add(cb.or(
                    cb.like(cb.lower(countRoot.get("name")), searchPattern),
                    cb.like(cb.lower(countRoot.get("description")), searchPattern)
            ));
        }
        if (categoryId != null) {
            countPredicates.add(cb.equal(countRoot.get("category").get("id"), categoryId));
        }
        if (minPrice != null) {
            countPredicates.add(cb.greaterThanOrEqualTo(countRoot.get("price"), minPrice));
        }
        if (maxPrice != null) {
            countPredicates.add(cb.lessThanOrEqualTo(countRoot.get("price"), maxPrice));
        }
        if (minRating != null) {
            countPredicates.add(cb.greaterThanOrEqualTo(countRoot.get("averageRating"), minRating));
        }
        countQuery.select(cb.count(countRoot)).where(countPredicates.toArray(new Predicate[0]));
        long total = entityManager.createQuery(countQuery).getSingleResult();

        List<ProductDTO> dtos = products.stream()
                .map(productService::mapToDTO)
                .collect(Collectors.toList());

        return new PageImpl<>(dtos, pageable, total);
    }

    @Transactional(readOnly = true)
    public Page<ProductDTO> filterByPriceRange(BigDecimal min, BigDecimal max, Pageable pageable) {
        return productRepository.findByPriceRange(min, max, pageable)
                .map(productService::mapToDTO);
    }

    @Transactional(readOnly = true)
    public Page<ProductDTO> filterByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategoryIdAndActiveTrue(categoryId, pageable)
                .map(productService::mapToDTO);
    }
}
