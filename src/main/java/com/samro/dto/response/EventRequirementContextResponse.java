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
public class EventRequirementContextResponse {
    private Long id;
    private String title;
    private Long businessTypeId;
    private BigDecimal budgetAllocated;
    private String status;
    private List<KeyValueDto> metadata;
}
