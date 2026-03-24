package com.samro.mapper;

import com.samro.domain.*;
import com.samro.dto.KeyValueDto;
import com.samro.dto.response.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public final class DtoMapper {

    private DtoMapper() {}

    public static List<KeyValueDto> toKeyValueDtos(List<KeyValue> list) {
        if (list == null) return Collections.emptyList();
        return list.stream().map(kv -> new KeyValueDto(kv.getKey(), kv.getValue())).collect(Collectors.toList());
    }

    public static List<KeyValue> toKeyValues(List<KeyValueDto> list) {
        if (list == null) return Collections.emptyList();
        return list.stream().map(kv -> new KeyValue(kv.getKey(), kv.getValue())).collect(Collectors.toList());
    }

    public static UserResponse toUserResponse(User u) {
        return UserResponse.builder()
                .id(u.getId())
                .name(u.getName())
                .email(u.getEmail())
                .userType(u.getUserType())
                .status(u.getStatus())
                .location(u.getLocation())
                .createdAt(u.getCreatedAt())
                .build();
    }

    public static EventTypeResponse toEventTypeResponse(EventType et) {
        return EventTypeResponse.builder()
                .id(et.getId())
                .name(et.getName())
                .description(et.getDescription())
                .build();
    }

    public static BusinessTypeResponse toBusinessTypeResponse(BusinessType bt) {
        return BusinessTypeResponse.builder()
                .id(bt.getId())
                .name(bt.getName())
                .description(bt.getDescription())
                .build();
    }

    public static EventTypeBusinessTypeResponse toEventTypeBusinessTypeResponse(EventTypeBusinessType m) {
        return EventTypeBusinessTypeResponse.builder()
                .id(m.getId())
                .eventTypeId(m.getEventTypeId())
                .businessTypeId(m.getBusinessTypeId())
                .isRequired(m.getIsRequired())
                .priorityWeight(m.getPriorityWeight())
                .build();
    }

    public static BusinessTypeMappingResponse toBusinessTypeMappingResponse(EventTypeBusinessType m, String businessTypeName) {
        return BusinessTypeMappingResponse.builder()
                .businessTypeId(m.getBusinessTypeId())
                .businessTypeName(businessTypeName)
                .isRequired(m.getIsRequired())
                .priorityWeight(m.getPriorityWeight())
                .build();
    }

    public static EventRequirementSummaryResponse toRequirementSummary(EventRequirement r) {
        return EventRequirementSummaryResponse.builder()
                .id(r.getId())
                .businessTypeId(r.getBusinessTypeId())
                .title(r.getTitle())
                .budgetAllocated(r.getBudgetAllocated())
                .status(r.getStatus())
                .build();
    }

    public static EventRequirementResponse toEventRequirementResponse(EventRequirement r, List<KeyValue> metadata) {
        return EventRequirementResponse.builder()
                .id(r.getId())
                .eventId(r.getEventId())
                .businessTypeId(r.getBusinessTypeId())
                .title(r.getTitle())
                .budgetAllocated(r.getBudgetAllocated())
                .status(r.getStatus())
                .metadata(toKeyValueDtos(metadata))
                .build();
    }

    public static EventRequirementContextResponse toEventRequirementContextResponse(EventRequirement r, List<KeyValue> metadata) {
        return EventRequirementContextResponse.builder()
                .id(r.getId())
                .title(r.getTitle())
                .businessTypeId(r.getBusinessTypeId())
                .budgetAllocated(r.getBudgetAllocated())
                .status(r.getStatus())
                .metadata(toKeyValueDtos(metadata))
                .build();
    }

    public static BusinessResponse toBusinessResponse(Business b, List<KeyValue> metadata) {
        return BusinessResponse.builder()
                .id(b.getId())
                .businessTypeId(b.getBusinessTypeId())
                .name(b.getName())
                .description(b.getDescription())
                .location(b.getLocation())
                .rating(b.getRating())
                .metadata(toKeyValueDtos(metadata))
                .build();
    }

    public static BusinessPricingResponse toBusinessPricingResponse(BusinessPricing p, List<KeyValue> metadata) {
        return BusinessPricingResponse.builder()
                .id(p.getId())
                .pricingModel(p.getPricingModel())
                .currency(p.getCurrency())
                .basePrice(p.getBasePrice())
                .pricePerUnit(p.getPricePerUnit())
                .minPrice(p.getMinPrice())
                .maxPrice(p.getMaxPrice())
                .metadata(toKeyValueDtos(metadata))
                .build();
    }

    public static BusinessMemberResponse toBusinessMemberResponse(BusinessMember m) {
        return BusinessMemberResponse.builder()
                .id(m.getId())
                .businessId(m.getBusinessId())
                .userId(m.getUserId())
                .role(m.getRole())
                .build();
    }

    public static MatchResponse toMatchResponse(MatchResult m, String businessName) {
        return MatchResponse.builder()
                .id(m.getId())
                .businessId(m.getBusinessId())
                .businessName(businessName)
                .matchScore(m.getMatchScore())
                .estimatedPrice(m.getEstimatedPrice())
                .reasoning(m.getReasoning())
                .status(m.getStatus())
                .build();
    }

    public static LeadResponse toLeadResponse(Lead l) {
        return LeadResponse.builder()
                .id(l.getId())
                .eventId(l.getEventId())
                .eventRequirementId(l.getEventRequirementId())
                .businessId(l.getBusinessId())
                .userId(l.getUserId())
                .status(l.getStatus())
                .message(l.getMessage())
                .build();
    }

    public static CreatedRequirementResponse toCreatedRequirementResponse(EventRequirement r) {
        return CreatedRequirementResponse.builder()
                .id(r.getId())
                .businessTypeId(r.getBusinessTypeId())
                .title(r.getTitle())
                .budgetAllocated(r.getBudgetAllocated())
                .build();
    }

    public static EventSummaryResponse toEventSummaryResponse(Event e) {
        return EventSummaryResponse.builder()
                .id(e.getId())
                .title(e.getTitle())
                .location(e.getLocation())
                .budget(e.getBudget())
                .guestCount(e.getGuestCount())
                .eventDate(e.getEventDate())
                .status(e.getStatus())
                .build();
    }

    public static BusinessPricingSummary toBusinessPricingSummary(BusinessPricing p) {
        return BusinessPricingSummary.builder()
                .pricingModel(p.getPricingModel())
                .minPrice(p.getMinPrice())
                .maxPrice(p.getMaxPrice())
                .build();
    }
}
