package com.samro.service;

import com.samro.dao.*;
import com.samro.domain.*;
import com.samro.dto.request.GenerateMatchesRequest;
import com.samro.dto.request.UpdateMatchStatusRequest;
import com.samro.dto.response.GenerateMatchesResponse;
import com.samro.dto.response.MatchResponse;
import com.samro.exception.ResourceNotFoundException;
import com.samro.mapper.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MatchService {
    private final MatchResultDao matchResultDao;
    private final EventRequirementDao requirementDao;
    private final EventDao eventDao;
    private final MetadataDao metadataDao;
    private final BusinessDao businessDao;
    private final BusinessPricingDao pricingDao;

    public MatchService(MatchResultDao matchResultDao, EventRequirementDao requirementDao, EventDao eventDao,
                        MetadataDao metadataDao, BusinessDao businessDao, BusinessPricingDao pricingDao) {
        this.matchResultDao = matchResultDao;
        this.requirementDao = requirementDao;
        this.eventDao = eventDao;
        this.metadataDao = metadataDao;
        this.businessDao = businessDao;
        this.pricingDao = pricingDao;
    }

    @Transactional
    public GenerateMatchesResponse generateMatches(Long requirementId, GenerateMatchesRequest req) {
        var requirement = requirementDao.findById(requirementId)
                .orElseThrow(() -> new ResourceNotFoundException("Requirement not found: " + requirementId));
        var event = eventDao.findById(requirement.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        var reqMetadata = metadataDao.findEventRequirementMetadata(requirementId);
        var reqMetadataMap = reqMetadata.stream().collect(Collectors.toMap(KeyValue::getKey, kv -> kv.getValue() != null ? kv.getValue() : ""));

        var businesses = businessDao.findByBusinessTypeId(requirement.getBusinessTypeId());
        var limit = req.getLimit() != null && req.getLimit() > 0 ? Math.min(req.getLimit(), 50) : 10;

        var scored = new ArrayList<ScoredBusiness>();
        for (var b : businesses) {
            var pricing = pricingDao.findByBusinessId(b.getId()).stream().findFirst();
            var businessMetadata = metadataDao.findBusinessMetadata(b.getId());
            var bizMetadataMap = businessMetadata.stream().collect(Collectors.toMap(KeyValue::getKey, kv -> kv.getValue() != null ? kv.getValue() : ""));

            double score = 0.0;
            var reasons = new ArrayList<String>();

            if (event.getLocation() != null && b.getLocation() != null && event.getLocation().equalsIgnoreCase(b.getLocation())) {
                score += 0.30;
                reasons.add("Location match");
            }

            var estimatedPrice = estimatePrice(pricing.orElse(null));
            if (requirement.getBudgetAllocated() != null && estimatedPrice != null) {
                if (estimatedPrice.compareTo(requirement.getBudgetAllocated()) <= 0) {
                    score += 0.30;
                    reasons.add("Fits budget");
                } else if (estimatedPrice.compareTo(requirement.getBudgetAllocated().multiply(BigDecimal.valueOf(1.2))) <= 0) {
                    score += 0.15;
                    reasons.add("Near budget");
                }
            }

            if (b.getRating() != null) {
                score += b.getRating().doubleValue() / 5.0 * 0.20;
                reasons.add("Rating " + b.getRating());
            }

            var overlap = reqMetadataMap.keySet().stream()
                    .filter(k -> bizMetadataMap.containsKey(k) && Objects.equals(reqMetadataMap.get(k), bizMetadataMap.get(k)))
                    .count();
            if (!reqMetadataMap.isEmpty()) {
                score += (overlap * 1.0 / reqMetadataMap.size()) * 0.20;
                if (overlap > 0) reasons.add("Metadata match");
            }

            score = Math.min(1.0, score);
            scored.add(new ScoredBusiness(b, estimatedPrice, score, String.join(", ", reasons)));
        }

        scored.sort((a, b) -> Double.compare(b.score, a.score));
        var top = scored.stream().limit(limit).collect(Collectors.toList());

        var matches = new ArrayList<MatchResponse>();
        for (var s : top) {
            var match = MatchResult.builder()
                    .eventId(event.getId())
                    .eventRequirementId(requirementId)
                    .businessId(s.business.getId())
                    .matchScore(BigDecimal.valueOf(s.score).setScale(2, RoundingMode.HALF_UP))
                    .estimatedPrice(s.estimatedPrice)
                    .reasoning(s.reasoning)
                    .status("suggested")
                    .build();
            match = matchResultDao.insert(match);
            matches.add(DtoMapper.toMatchResponse(match, s.business.getName()));
        }

        return GenerateMatchesResponse.builder()
                .requirementId(requirementId)
                .matches(matches)
                .build();
    }

    private BigDecimal estimatePrice(BusinessPricing p) {
        if (p == null) return null;
        if (p.getBasePrice() != null) return p.getBasePrice();
        if (p.getMinPrice() != null && p.getMaxPrice() != null) {
            return p.getMinPrice().add(p.getMaxPrice()).divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
        }
        return null;
    }

    public List<MatchResponse> listByRequirementId(Long requirementId) {
        var matches = matchResultDao.findByRequirementId(requirementId);
        return matches.stream()
                .map(m -> {
                    var bizName = businessDao.findById(m.getBusinessId()).map(Business::getName).orElse(null);
                    return DtoMapper.toMatchResponse(m, bizName);
                })
                .collect(Collectors.toList());
    }

    public List<MatchResponse> listByEventId(Long eventId) {
        var matches = matchResultDao.findByEventId(eventId);
        return matches.stream()
                .map(m -> {
                    var bizName = businessDao.findById(m.getBusinessId()).map(Business::getName).orElse(null);
                    return DtoMapper.toMatchResponse(m, bizName);
                })
                .collect(Collectors.toList());
    }

    public MatchResponse updateStatus(Long matchId, UpdateMatchStatusRequest req) {
        var match = matchResultDao.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found: " + matchId));
        matchResultDao.updateStatus(matchId, req.getStatus());
        var bizName = businessDao.findById(match.getBusinessId()).map(Business::getName).orElse(null);
        return DtoMapper.toMatchResponse(match.toBuilder().status(req.getStatus()).build(), bizName);
    }

    public Optional<MatchResult> findById(Long id) {
        return matchResultDao.findById(id);
    }

    private record ScoredBusiness(Business business, BigDecimal estimatedPrice, double score, String reasoning) {}
}
