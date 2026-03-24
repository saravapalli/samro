package com.samro.dto.request;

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
public class UpdateBusinessRequest {
    private String name;
    private String description;
    private String location;
    private BigDecimal rating;
    private List<KeyValueDto> metadata;
}
