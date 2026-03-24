package com.samro.service;

import com.samro.dao.EventDao;
import com.samro.dao.EventRequirementDao;
import com.samro.dao.LeadDao;
import com.samro.dao.MatchResultDao;
import com.samro.dao.MetadataDao;
import com.samro.domain.Event;
import com.samro.domain.KeyValue;
import com.samro.dto.request.CreateEventRequest;
import com.samro.dto.request.UpdateEventRequest;
import com.samro.dto.response.EventRequirementSummaryResponse;
import com.samro.dto.response.EventResponse;
import com.samro.exception.ResourceNotFoundException;
import com.samro.mapper.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventService {
    private final EventDao eventDao;
    private final MetadataDao metadataDao;
    private final EventRequirementDao requirementDao;
    private final MatchResultDao matchResultDao;
    private final LeadDao leadDao;

    public EventService(EventDao eventDao, MetadataDao metadataDao, EventRequirementDao requirementDao,
                        MatchResultDao matchResultDao, LeadDao leadDao) {
        this.eventDao = eventDao;
        this.metadataDao = metadataDao;
        this.requirementDao = requirementDao;
        this.matchResultDao = matchResultDao;
        this.leadDao = leadDao;
    }

    @Transactional
    public EventResponse create(CreateEventRequest req) {
        var event = Event.builder()
                .userId(req.getUserId())
                .eventTypeId(req.getEventTypeId())
                .title(req.getTitle())
                .location(req.getLocation())
                .budget(req.getBudget())
                .guestCount(req.getGuestCount())
                .eventDate(req.getEventDate())
                .status(req.getStatus() != null ? req.getStatus() : "draft")
                .build();
        event = eventDao.insert(event);
        var metadata = DtoMapper.toKeyValues(req.getMetadata());
        metadataDao.insertEventMetadata(event.getId(), metadata);
        var metaList = metadataDao.findEventMetadata(event.getId());
        var requirements = requirementDao.findByEventId(event.getId()).stream()
                .map(DtoMapper::toRequirementSummary)
                .collect(Collectors.toList());
        return toEventResponse(event, metaList, requirements);
    }

    public EventResponse getById(Long id) {
        var event = eventDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found: " + id));
        var metadata = metadataDao.findEventMetadata(id);
        var requirements = requirementDao.findByEventId(id).stream()
                .map(DtoMapper::toRequirementSummary)
                .collect(Collectors.toList());
        return toEventResponse(event, metadata, requirements);
    }

    public List<EventResponse> listByUserId(Long userId) {
        return eventDao.findByUserId(userId).stream()
                .map(e -> {
                    var meta = metadataDao.findEventMetadata(e.getId());
                    var reqs = requirementDao.findByEventId(e.getId()).stream()
                            .map(DtoMapper::toRequirementSummary)
                            .collect(Collectors.toList());
                    return toEventResponse(e, meta, reqs);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public EventResponse update(Long id, UpdateEventRequest req) {
        var event = eventDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found: " + id));
        event = event.toBuilder()
                .title(req.getTitle())
                .location(req.getLocation())
                .budget(req.getBudget())
                .guestCount(req.getGuestCount())
                .eventDate(req.getEventDate())
                .status(req.getStatus())
                .build();
        eventDao.update(event);
        metadataDao.deleteEventMetadata(id);
        var metadata = DtoMapper.toKeyValues(req.getMetadata());
        metadataDao.insertEventMetadata(id, metadata);
        var metaList = metadataDao.findEventMetadata(id);
        var requirements = requirementDao.findByEventId(id).stream()
                .map(DtoMapper::toRequirementSummary)
                .collect(Collectors.toList());
        return toEventResponse(event, metaList, requirements);
    }

    @Transactional
    public void delete(Long id) {
        if (!eventDao.findById(id).isPresent()) {
            throw new ResourceNotFoundException("Event not found: " + id);
        }
        requirementDao.findByEventId(id).forEach(r -> {
            metadataDao.deleteEventRequirementMetadata(r.getId());
            requirementDao.deleteById(r.getId());
        });
        matchResultDao.deleteByEventId(id);
        leadDao.deleteByEventId(id);
        metadataDao.deleteEventMetadata(id);
        eventDao.deleteById(id);
    }

    private EventResponse toEventResponse(Event event, List<KeyValue> metadata, List<EventRequirementSummaryResponse> requirements) {
        return EventResponse.builder()
                .id(event.getId())
                .userId(event.getUserId())
                .eventTypeId(event.getEventTypeId())
                .title(event.getTitle())
                .location(event.getLocation())
                .budget(event.getBudget())
                .guestCount(event.getGuestCount())
                .eventDate(event.getEventDate())
                .status(event.getStatus())
                .metadata(DtoMapper.toKeyValueDtos(metadata))
                .requirements(requirements)
                .build();
    }
}
