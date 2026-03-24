package com.samro.service;

import com.samro.dao.BusinessTypeDao;
import com.samro.domain.BusinessType;
import com.samro.dto.request.CreateBusinessTypeRequest;
import com.samro.dto.response.BusinessTypeResponse;
import com.samro.exception.ResourceNotFoundException;
import com.samro.mapper.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BusinessTypeService {
    private final BusinessTypeDao businessTypeDao;

    public BusinessTypeService(BusinessTypeDao businessTypeDao) {
        this.businessTypeDao = businessTypeDao;
    }

    @Transactional
    public BusinessTypeResponse create(CreateBusinessTypeRequest req) {
        var bt = BusinessType.builder()
                .name(req.getName())
                .description(req.getDescription())
                .build();
        bt = businessTypeDao.insert(bt);
        return DtoMapper.toBusinessTypeResponse(bt);
    }

    public List<BusinessTypeResponse> list() {
        return businessTypeDao.findAll().stream().map(DtoMapper::toBusinessTypeResponse).collect(Collectors.toList());
    }

    public BusinessTypeResponse getById(Long id) {
        return businessTypeDao.findById(id)
                .map(DtoMapper::toBusinessTypeResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Business type not found: " + id));
    }
}
