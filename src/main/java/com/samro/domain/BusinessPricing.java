package com.samro.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class BusinessPricing {
    private Long id;
    private Long businessId;
    private String pricingModel;
    private String currency;
    private BigDecimal basePrice;
    private BigDecimal pricePerUnit;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Instant createdAt;
    private Instant updatedAt;
}
