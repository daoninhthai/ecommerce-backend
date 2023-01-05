package com.daoninhthai.ecommerce.repository;

import com.daoninhthai.ecommerce.entity.RecentlyViewed;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RecentlyViewedRepository extends JpaRepository<RecentlyViewed, Long> {

    @Query("SELECT rv FROM RecentlyViewed rv JOIN FETCH rv.product WHERE rv.user.id = :userId ORDER BY rv.viewedAt DESC")
    List<RecentlyViewed> findByUserIdOrderByViewedAtDesc(@Param("userId") Long userId, Pageable pageable);

    Optional<RecentlyViewed> findByUserIdAndProductId(Long userId, Long productId);
}
