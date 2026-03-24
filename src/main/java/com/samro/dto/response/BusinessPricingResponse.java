package com.samro.dto.response;

import com.samro.dto.KeyValueDto;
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
public class BusinessPricingResponse {
    private Long id;
    private String pricingModel;
    private String currency;
    private BigDecimal basePrice;
    private BigDecimal pricePerUnit;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private List<KeyValueDto> metadata;
}
