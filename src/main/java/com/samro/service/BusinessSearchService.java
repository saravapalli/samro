package com.samro.service;

import com.samro.dao.BusinessDao;
import com.samro.dao.BusinessPricingDao;
import com.samro.dao.MetadataDao;
import com.samro.domain.KeyValue;
import com.samro.dto.request.BusinessSearchRequest;
import com.samro.dto.response.BusinessPricingSummary;
import com.samro.dto.response.BusinessSearchResponse;
import com.samro.dto.response.BusinessSearchResultResponse;
import com.samro.mapper.DtoMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BusinessSearchService {
    private final BusinessDao businessDao;
    private final BusinessPricingDao pricingDao;
    private final MetadataDao metadataDao;

    public BusinessSearchService(BusinessDao businessDao, BusinessPricingDao pricingDao, MetadataDao metadataDao) {
        this.businessDao = businessDao;
        this.pricingDao = pricingDao;
        this.metadataDao = metadataDao;
    }

    public BusinessSearchResponse search(BusinessSearchRequest req) {
        List<com.samro.domain.Business> businesses;
        if (req.getBusinessTypeId() != null) {
            businesses = businessDao.findByBusinessTypeId(req.getBusinessTypeId());
        } else {
            businesses = businessDao.findAll(null, req.getLocation(), null);
        }

        var limit = req.getLimit() != null && req.getLimit() > 0 ? Math.min(req.getLimit(), 50) : 20;
        var filterMap = req.getFilters() != null && !req.getFilters().isEmpty()
                ? req.getFilters().stream().collect(Collectors.toMap(f -> f.getKey(), f -> f.getValue() != null ? f.getValue() : "", (a, b) -> b))
                : java.util.Collections.<String, String>emptyMap();

        var results = businesses.stream()
                .filter(b -> {
                    if (req.getLocation() != null && (b.getLocation() == null || !b.getLocation().equalsIgnoreCase(req.getLocation())))
                        return false;
                    if (req.getMaxBudget() != null) {
                        var pricing = pricingDao.findByBusinessId(b.getId()).stream().findFirst().orElse(null);
                        var minPrice = pricing != null ? pricing.getMinPrice() : null;
                        if (minPrice != null && minPrice.compareTo(req.getMaxBudget()) > 0) return false;
                    }
                    if (!filterMap.isEmpty()) {
                        var bizMeta = metadataDao.findBusinessMetadata(b.getId()).stream()
                                .collect(Collectors.toMap(KeyValue::getKey, kv -> kv.getValue() != null ? kv.getValue() : ""));
                        for (var e : filterMap.entrySet()) {
                            if (!e.getValue().equals(bizMeta.getOrDefault(e.getKey(), ""))) return false;
                        }
                    }
                    return true;
                })
                .limit(limit)
                .map(b -> {
                    var pricing = pricingDao.findByBusinessId(b.getId()).stream().findFirst().orElse(null);
                    var meta = metadataDao.findBusinessMetadata(b.getId());
                    var summary = pricing != null ? DtoMapper.toBusinessPricingSummary(pricing) : null;
                    return BusinessSearchResultResponse.builder()
                            .businessId(b.getId())
                            .name(b.getName())
                            .location(b.getLocation())
                            .rating(b.getRating())
                            .pricing(summary)
                            .metadata(DtoMapper.toKeyValueDtos(meta))
                            .build();
                })
                .collect(Collectors.toList());

        return BusinessSearchResponse.builder().results(results).build();
    }
}
