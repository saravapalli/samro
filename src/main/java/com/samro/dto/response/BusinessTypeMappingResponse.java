package com.samro.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BusinessTypeMappingResponse {
    private Long businessTypeId;
    private String businessTypeName;
    private Boolean isRequired;
    private Integer priorityWeight;
}
