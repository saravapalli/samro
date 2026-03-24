package com.samro.service;

import com.samro.dao.EventDao;
import com.samro.dao.EventRequirementDao;
import com.samro.dao.MetadataDao;
import com.samro.domain.EventRequirement;
import com.samro.dto.request.CreateEventRequirementRequest;
import com.samro.dto.request.UpdateEventRequirementRequest;
import com.samro.dto.response.EventRequirementResponse;
import com.samro.exception.ResourceNotFoundException;
import com.samro.mapper.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventRequirementService {
    private final EventRequirementDao requirementDao;
    private final MetadataDao metadataDao;
    private final EventDao eventDao;

    public EventRequirementService(EventRequirementDao requirementDao, MetadataDao metadataDao, EventDao eventDao) {
        this.requirementDao = requirementDao;
        this.metadataDao = metadataDao;
        this.eventDao = eventDao;
    }

    @Transactional
    public EventRequirementResponse create(Long eventId, CreateEventRequirementRequest req) {
        if (!eventDao.findById(eventId).isPresent()) {
            throw new ResourceNotFoundException("Event not found: " + eventId);
        }
        var reqDomain = EventRequirement.builder()
                .eventId(eventId)
                .businessTypeId(req.getBusinessTypeId())
                .title(req.getTitle())
                .budgetAllocated(req.getBudgetAllocated())
                .status(req.getStatus() != null ? req.getStatus() : "open")
                .build();
        reqDomain = requirementDao.insert(reqDomain);
        var metadata = DtoMapper.toKeyValues(req.getMetadata());
        metadataDao.insertEventRequirementMetadata(reqDomain.getId(), metadata);
        var metaList = metadataDao.findEventRequirementMetadata(reqDomain.getId());
        return DtoMapper.toEventRequirementResponse(reqDomain, metaList);
    }

    public EventRequirementResponse getById(Long id) {
        var req = requirementDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Requirement not found: " + id));
        var metadata = metadataDao.findEventRequirementMetadata(id);
        return DtoMapper.toEventRequirementResponse(req, metadata);
    }

    public List<EventRequirementResponse> listByEventId(Long eventId) {
        return requirementDao.findByEventId(eventId).stream()
                .map(r -> {
                    var meta = metadataDao.findEventRequirementMetadata(r.getId());
                    return DtoMapper.toEventRequirementResponse(r, meta);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public EventRequirementResponse update(Long id, UpdateEventRequirementRequest req) {
        var existing = requirementDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Requirement not found: " + id));
        var updated = existing.toBuilder()
                .businessTypeId(req.getBusinessTypeId() != null ? req.getBusinessTypeId() : existing.getBusinessTypeId())
                .title(req.getTitle())
                .budgetAllocated(req.getBudgetAllocated())
                .status(req.getStatus())
                .build();
        requirementDao.update(updated);
        metadataDao.deleteEventRequirementMetadata(id);
        var metadata = DtoMapper.toKeyValues(req.getMetadata());
        metadataDao.insertEventRequirementMetadata(id, metadata);
        var metaList = metadataDao.findEventRequirementMetadata(id);
        return DtoMapper.toEventRequirementResponse(updated, metaList);
    }

    @Transactional
    public void delete(Long id) {
        if (!requirementDao.findById(id).isPresent()) {
            throw new ResourceNotFoundException("Requirement not found: " + id);
        }
        metadataDao.deleteEventRequirementMetadata(id);
        requirementDao.deleteById(id);
    }
}
