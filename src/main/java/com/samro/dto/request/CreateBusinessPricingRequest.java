package com.samro.dto.request;

import jakarta.validation.constraints.NotBlank;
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
public class CreateBusinessPricingRequest {
    @NotBlank
    private String pricingModel;
    private String currency;
    private BigDecimal basePrice;
    private BigDecimal pricePerUnit;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private List<KeyValueDto> metadata;
}
