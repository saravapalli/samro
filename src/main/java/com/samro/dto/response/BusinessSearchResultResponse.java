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
public class BusinessSearchResultResponse {
    private Long businessId;
    private String name;
    private String location;
    private BigDecimal rating;
    private BusinessPricingSummary pricing;
    private List<KeyValueDto> metadata;
}
