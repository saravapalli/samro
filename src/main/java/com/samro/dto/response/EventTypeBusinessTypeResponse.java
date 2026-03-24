package com.samro.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventTypeBusinessTypeResponse {
    private Long id;
    private Long eventTypeId;
    private Long businessTypeId;
    private Boolean isRequired;
    private Integer priorityWeight;
}
