package com.daoninhthai.ecommerce.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewDTO {

    private Long id;
    private Long productId;
    private Long userId;
    private String userName;

    @NotNull
    @Min(1)
    @Max(5)
    private Integer rating;

    private String title;
    private String comment;
    private boolean verified;
    private LocalDateTime createdAt;
}
