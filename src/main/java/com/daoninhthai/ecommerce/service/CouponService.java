package com.daoninhthai.ecommerce.service;

import com.daoninhthai.ecommerce.dto.CouponDTO;
import com.daoninhthai.ecommerce.entity.Coupon;
import com.daoninhthai.ecommerce.entity.CouponType;
import com.daoninhthai.ecommerce.exception.BadRequestException;
import com.daoninhthai.ecommerce.exception.ResourceNotFoundException;
import com.daoninhthai.ecommerce.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CouponService {

    private final CouponRepository couponRepository;

    @Transactional(readOnly = true)
    public CouponDTO validate(String code) {
        Coupon coupon = couponRepository.findByCode(code.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Coupon", "code", code));

        validateCoupon(coupon);
        return mapToDTO(coupon);
    }

    @Transactional
    public CouponDTO.ApplyCouponResponse apply(String code, BigDecimal orderAmount) {
        Coupon coupon = couponRepository.findByCode(code.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Coupon", "code", code));

        validateCoupon(coupon);

        if (coupon.getMinOrderAmount() != null && orderAmount.compareTo(coupon.getMinOrderAmount()) < 0) {
            throw new BadRequestException("Minimum order amount not met: " + coupon.getMinOrderAmount());
        }

        BigDecimal discount = calculateDiscount(coupon, orderAmount);
        BigDecimal finalAmount = orderAmount.subtract(discount);
        if (finalAmount.compareTo(BigDecimal.ZERO) < 0) {
            finalAmount = BigDecimal.ZERO;
        }

        coupon.setUsedCount(coupon.getUsedCount() + 1);
        couponRepository.save(coupon);

        log.info("Applied coupon {} with discount {} on order amount {}", code, discount, orderAmount);

        return CouponDTO.ApplyCouponResponse.builder()
                .code(code)
                .type(coupon.getType().name())
                .discount(discount)
                .originalAmount(orderAmount)
                .finalAmount(finalAmount)
                .build();
    }

    @Transactional
    public CouponDTO createCoupon(CouponDTO dto) {
        if (couponRepository.existsByCode(dto.getCode().toUpperCase())) {
            throw new BadRequestException("Coupon code already exists: " + dto.getCode());
        }

        Coupon coupon = Coupon.builder()
                .code(dto.getCode().toUpperCase())
                .type(CouponType.valueOf(dto.getType()))
                .value(dto.getValue())
                .minOrderAmount(dto.getMinOrderAmount())
                .maxUses(dto.getMaxUses())
                .validFrom(dto.getValidFrom())
                .validTo(dto.getValidTo())
                .active(true)
                .build();

        Coupon saved = couponRepository.save(coupon);
        log.info("Created coupon: {}", saved.getCode());
        return mapToDTO(saved);
    }

    @Transactional
    public void deactivate(Long id) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon", "id", id));
        coupon.setActive(false);
        couponRepository.save(coupon);
        log.info("Deactivated coupon: {}", coupon.getCode());
    }

    @Transactional(readOnly = true)
    public List<CouponDTO> getActiveCoupons() {
        return couponRepository.findByActiveTrue().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private void validateCoupon(Coupon coupon) {
        if (!coupon.isActive()) {
            throw new BadRequestException("Coupon is inactive");
        }

        LocalDateTime now = LocalDateTime.now();
        if (coupon.getValidFrom() != null && now.isBefore(coupon.getValidFrom())) {
            throw new BadRequestException("Coupon is not yet valid");
        }
        if (coupon.getValidTo() != null && now.isAfter(coupon.getValidTo())) {
            throw new BadRequestException("Coupon has expired");
        }
        if (coupon.getMaxUses() != null && coupon.getUsedCount() >= coupon.getMaxUses()) {
            throw new BadRequestException("Coupon usage limit reached");
        }
    }

    private BigDecimal calculateDiscount(Coupon coupon, BigDecimal orderAmount) {
        return switch (coupon.getType()) {
            case PERCENTAGE -> orderAmount.multiply(coupon.getValue()).divide(BigDecimal.valueOf(100));
            case FIXED -> coupon.getValue();
            case FREE_SHIPPING -> BigDecimal.ZERO; // Shipping discount handled separately
        };
    }

    private CouponDTO mapToDTO(Coupon coupon) {
        return CouponDTO.builder()
                .id(coupon.getId())
                .code(coupon.getCode())
                .type(coupon.getType().name())
                .value(coupon.getValue())
                .minOrderAmount(coupon.getMinOrderAmount())
                .maxUses(coupon.getMaxUses())
                .usedCount(coupon.getUsedCount())
                .validFrom(coupon.getValidFrom())
                .validTo(coupon.getValidTo())
                .active(coupon.isActive())
                .build();
    }
}
