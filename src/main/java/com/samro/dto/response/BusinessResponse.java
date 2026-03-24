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
public class BusinessResponse {
    private Long id;
    private Long businessTypeId;
    private String name;
    private String description;
    private String location;
    private BigDecimal rating;
    private List<KeyValueDto> metadata;
}
