package com.samro.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BusinessPricingSummary {
    private String pricingModel;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
}
