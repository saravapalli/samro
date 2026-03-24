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
public class CreateEventTypeBusinessTypeRequest {
    @NotNull
    private Long eventTypeId;
    @NotNull
    private Long businessTypeId;
    private Boolean isRequired;
    private Integer priorityWeight;
}
