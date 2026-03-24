package com.samro.service;

import com.samro.dao.EventDao;
import com.samro.dao.LeadDao;
import com.samro.dao.MatchResultDao;
import com.samro.domain.Lead;
import com.samro.domain.MatchResult;
import com.samro.dto.request.CreateLeadFromMatchRequest;
import com.samro.dto.request.CreateLeadRequest;
import com.samro.dto.request.UpdateLeadStatusRequest;
import com.samro.dto.response.LeadResponse;
import com.samro.exception.ResourceNotFoundException;
import com.samro.mapper.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LeadService {
    private final LeadDao leadDao;
    private final MatchResultDao matchResultDao;
    private final EventDao eventDao;

    public LeadService(LeadDao leadDao, MatchResultDao matchResultDao, EventDao eventDao) {
        this.leadDao = leadDao;
        this.matchResultDao = matchResultDao;
        this.eventDao = eventDao;
    }

    @Transactional
    public LeadResponse createFromMatch(Long matchId, CreateLeadFromMatchRequest req) {
        var match = matchResultDao.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found: " + matchId));
        var event = eventDao.findById(match.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        var lead = Lead.builder()
                .eventId(match.getEventId())
                .eventRequirementId(match.getEventRequirementId())
                .businessId(match.getBusinessId())
                .userId(event.getUserId())
                .status("sent")
                .message(req.getMessage())
                .build();
        lead = leadDao.insert(lead);
        return DtoMapper.toLeadResponse(lead);
    }

    @Transactional
    public LeadResponse create(CreateLeadRequest req) {
        var lead = Lead.builder()
                .eventId(req.getEventId())
                .eventRequirementId(req.getEventRequirementId())
                .businessId(req.getBusinessId())
                .userId(req.getUserId())
                .status("sent")
                .message(req.getMessage())
                .build();
        lead = leadDao.insert(lead);
        return DtoMapper.toLeadResponse(lead);
    }

    public LeadResponse getById(Long id) {
        return leadDao.findById(id)
                .map(DtoMapper::toLeadResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found: " + id));
    }

    public List<LeadResponse> listByEventId(Long eventId) {
        return leadDao.findByEventId(eventId).stream().map(DtoMapper::toLeadResponse).collect(Collectors.toList());
    }

    public List<LeadResponse> listByBusinessId(Long businessId) {
        return leadDao.findByBusinessId(businessId).stream().map(DtoMapper::toLeadResponse).collect(Collectors.toList());
    }

    public LeadResponse updateStatus(Long id, UpdateLeadStatusRequest req) {
        var lead = leadDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found: " + id));
        leadDao.updateStatus(id, req.getStatus());
        return DtoMapper.toLeadResponse(lead.toBuilder().status(req.getStatus()).build());
    }
}
