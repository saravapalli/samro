package com.samro.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeadResponse {
    private Long id;
    private Long eventId;
    private Long eventRequirementId;
    private Long businessId;
    private Long userId;
    private String status;
    private String message;
}
