package com.samro.service;

import com.samro.dao.*;
import com.samro.domain.EventRequirement;
import com.samro.dto.request.AutoGenerateRequirementsRequest;
import com.samro.dto.response.AutoGenerateRequirementsResponse;
import com.samro.dto.response.BusinessTypeMappingResponse;
import com.samro.dto.response.CreatedRequirementResponse;
import com.samro.exception.ResourceNotFoundException;
import com.samro.mapper.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PlanningHelperService {
    private final EventDao eventDao;
    private final EventTypeBusinessTypeDao mappingDao;
    private final BusinessTypeDao businessTypeDao;
    private final EventRequirementDao requirementDao;
    private final MetadataDao metadataDao;

    public PlanningHelperService(EventDao eventDao, EventTypeBusinessTypeDao mappingDao,
                                 BusinessTypeDao businessTypeDao, EventRequirementDao requirementDao,
                                 MetadataDao metadataDao) {
        this.eventDao = eventDao;
        this.mappingDao = mappingDao;
        this.businessTypeDao = businessTypeDao;
        this.requirementDao = requirementDao;
        this.metadataDao = metadataDao;
    }

    public List<BusinessTypeMappingResponse> getSuggestedBusinessTypes(Long eventId) {
        var event = eventDao.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found: " + eventId));
        var mappings = mappingDao.findByEventTypeId(event.getEventTypeId());
        return mappings.stream()
                .map(m -> {
                    var btName = businessTypeDao.findById(m.getBusinessTypeId())
                            .map(bt -> bt.getName())
                            .orElse(null);
                    return DtoMapper.toBusinessTypeMappingResponse(m, btName);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public AutoGenerateRequirementsResponse autoGenerateRequirements(Long eventId, AutoGenerateRequirementsRequest req) {
        var event = eventDao.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found: " + eventId));
        var mappings = mappingDao.findByEventTypeId(event.getEventTypeId());
        var required = mappings.stream().filter(m -> Boolean.TRUE.equals(m.getIsRequired())).collect(Collectors.toList());

        var created = new ArrayList<CreatedRequirementResponse>();
        var totalWeight = required.stream().mapToInt(m -> m.getPriorityWeight() != null ? m.getPriorityWeight() : 1).sum();
        var budget = event.getBudget() != null ? event.getBudget() : BigDecimal.ZERO;

        for (var m : required) {
            var exists = requirementDao.existsByEventIdAndBusinessTypeId(eventId, m.getBusinessTypeId());
            if (exists && !Boolean.TRUE.equals(req.getOverwrite())) continue;
            if (exists && Boolean.TRUE.equals(req.getOverwrite())) {
                var existing = requirementDao.findByEventId(eventId).stream()
                        .filter(r -> r.getBusinessTypeId().equals(m.getBusinessTypeId()))
                        .findFirst();
                existing.ifPresent(r -> {
                    metadataDao.deleteEventRequirementMetadata(r.getId());
                    requirementDao.deleteById(r.getId());
                });
            }

            var btName = businessTypeDao.findById(m.getBusinessTypeId()).map(bt -> bt.getName()).orElse("requirement");
            var weight = m.getPriorityWeight() != null ? m.getPriorityWeight() : 1;
            var allocated = totalWeight > 0 ? budget.multiply(BigDecimal.valueOf(weight)).divide(BigDecimal.valueOf(totalWeight), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

            var reqDomain = EventRequirement.builder()
                    .eventId(eventId)
                    .businessTypeId(m.getBusinessTypeId())
                    .title(btName)
                    .budgetAllocated(allocated)
                    .status("open")
                    .build();
            reqDomain = requirementDao.insert(reqDomain);
            created.add(DtoMapper.toCreatedRequirementResponse(reqDomain));
        }

        return AutoGenerateRequirementsResponse.builder()
                .eventId(eventId)
                .createdRequirements(created)
                .build();
    }
}
