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
public class MatchResponse {
    private Long id;
    private Long businessId;
    private String businessName;
    private BigDecimal matchScore;
    private BigDecimal estimatedPrice;
    private String reasoning;
    private String status;
}
