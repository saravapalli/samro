package com.samro.service;

import com.samro.dao.EventTypeDao;
import com.samro.domain.EventType;
import com.samro.dto.request.CreateEventTypeRequest;
import com.samro.dto.response.EventTypeResponse;
import com.samro.exception.ResourceNotFoundException;
import com.samro.mapper.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventTypeService {
    private final EventTypeDao eventTypeDao;

    public EventTypeService(EventTypeDao eventTypeDao) {
        this.eventTypeDao = eventTypeDao;
    }

    @Transactional
    public EventTypeResponse create(CreateEventTypeRequest req) {
        var et = EventType.builder()
                .name(req.getName())
                .description(req.getDescription())
                .build();
        et = eventTypeDao.insert(et);
        return DtoMapper.toEventTypeResponse(et);
    }

    public List<EventTypeResponse> list() {
        return eventTypeDao.findAll().stream().map(DtoMapper::toEventTypeResponse).collect(Collectors.toList());
    }

    public EventTypeResponse getById(Long id) {
        return eventTypeDao.findById(id)
                .map(DtoMapper::toEventTypeResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Event type not found: " + id));
    }
}
