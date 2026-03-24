package com.samro.service;

import com.samro.dao.BusinessTypeDao;
import com.samro.dao.EventTypeBusinessTypeDao;
import com.samro.domain.EventTypeBusinessType;
import com.samro.dto.request.CreateEventTypeBusinessTypeRequest;
import com.samro.dto.response.BusinessTypeMappingResponse;
import com.samro.dto.response.EventTypeBusinessTypeResponse;
import com.samro.exception.ResourceNotFoundException;
import com.samro.mapper.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventTypeBusinessTypeService {
    private final EventTypeBusinessTypeDao mappingDao;
    private final BusinessTypeDao businessTypeDao;

    public EventTypeBusinessTypeService(EventTypeBusinessTypeDao mappingDao, BusinessTypeDao businessTypeDao) {
        this.mappingDao = mappingDao;
        this.businessTypeDao = businessTypeDao;
    }

    @Transactional
    public EventTypeBusinessTypeResponse create(CreateEventTypeBusinessTypeRequest req) {
        var m = EventTypeBusinessType.builder()
                .eventTypeId(req.getEventTypeId())
                .businessTypeId(req.getBusinessTypeId())
                .isRequired(req.getIsRequired() != null ? req.getIsRequired() : true)
                .priorityWeight(req.getPriorityWeight() != null ? req.getPriorityWeight() : 1)
                .build();
        m = mappingDao.insert(m);
        return DtoMapper.toEventTypeBusinessTypeResponse(m);
    }

    public List<BusinessTypeMappingResponse> listByEventTypeId(Long eventTypeId) {
        var mappings = mappingDao.findByEventTypeId(eventTypeId);
        return mappings.stream()
                .map(m -> {
                    var btName = businessTypeDao.findById(m.getBusinessTypeId())
                            .map(com.samro.domain.BusinessType::getName)
                            .orElse(null);
                    return DtoMapper.toBusinessTypeMappingResponse(m, btName);
                })
                .collect(Collectors.toList());
    }
}
