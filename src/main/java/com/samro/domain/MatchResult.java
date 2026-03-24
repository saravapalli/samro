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
public class MatchResult {
    private Long id;
    private Long eventId;
    private Long eventRequirementId;
    private Long businessId;
    private BigDecimal matchScore;
    private BigDecimal estimatedPrice;
    private String reasoning;
    private String status;
    private Instant createdAt;
}
