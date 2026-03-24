package com.samro.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateLeadRequest {
    @NotNull
    private Long eventId;
    private Long eventRequirementId;
    @NotNull
    private Long businessId;
    @NotNull
    private Long userId;
    private String message;
}
