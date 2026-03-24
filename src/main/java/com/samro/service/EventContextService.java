package com.samro.service;

import com.samro.dao.EventDao;
import com.samro.dao.EventRequirementDao;
import com.samro.dao.MetadataDao;
import com.samro.dto.response.EventContextResponse;
import com.samro.dto.response.EventSummaryResponse;
import com.samro.dto.response.EventRequirementContextResponse;
import com.samro.exception.ResourceNotFoundException;
import com.samro.mapper.DtoMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventContextService {
    private final EventDao eventDao;
    private final EventRequirementDao requirementDao;
    private final MetadataDao metadataDao;

    public EventContextService(EventDao eventDao, EventRequirementDao requirementDao, MetadataDao metadataDao) {
        this.eventDao = eventDao;
        this.requirementDao = requirementDao;
        this.metadataDao = metadataDao;
    }

    public EventContextResponse getEventContext(Long eventId) {
        var event = eventDao.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found: " + eventId));
        var eventMeta = metadataDao.findEventMetadata(eventId);
        var requirements = requirementDao.findByEventId(eventId).stream()
                .map(r -> {
                    var meta = metadataDao.findEventRequirementMetadata(r.getId());
                    return DtoMapper.toEventRequirementContextResponse(r, meta);
                })
                .collect(Collectors.toList());

        return EventContextResponse.builder()
                .event(DtoMapper.toEventSummaryResponse(event))
                .eventMetadata(DtoMapper.toKeyValueDtos(eventMeta))
                .requirements(requirements)
                .build();
    }
}
