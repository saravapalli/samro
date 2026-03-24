package com.samro.service;

import com.samro.dao.BusinessDao;
import com.samro.dao.BusinessPricingDao;
import com.samro.dao.MetadataDao;
import com.samro.domain.BusinessPricing;
import com.samro.dto.request.CreateBusinessPricingRequest;
import com.samro.dto.response.BusinessPricingResponse;
import com.samro.exception.ResourceNotFoundException;
import com.samro.mapper.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BusinessPricingService {
    private final BusinessPricingDao pricingDao;
    private final MetadataDao metadataDao;
    private final BusinessDao businessDao;

    public BusinessPricingService(BusinessPricingDao pricingDao, MetadataDao metadataDao, BusinessDao businessDao) {
        this.pricingDao = pricingDao;
        this.metadataDao = metadataDao;
        this.businessDao = businessDao;
    }

    @Transactional
    public BusinessPricingResponse create(Long businessId, CreateBusinessPricingRequest req) {
        if (!businessDao.findById(businessId).isPresent()) {
            throw new ResourceNotFoundException("Business not found: " + businessId);
        }
        var pricing = BusinessPricing.builder()
                .businessId(businessId)
                .pricingModel(req.getPricingModel())
                .currency(req.getCurrency() != null ? req.getCurrency() : "USD")
                .basePrice(req.getBasePrice())
                .pricePerUnit(req.getPricePerUnit())
                .minPrice(req.getMinPrice())
                .maxPrice(req.getMaxPrice())
                .build();
        pricing = pricingDao.insert(pricing);
        var metadata = DtoMapper.toKeyValues(req.getMetadata());
        metadataDao.insertBusinessPricingMetadata(pricing.getId(), metadata);
        var metaList = metadataDao.findBusinessPricingMetadata(pricing.getId());
        return DtoMapper.toBusinessPricingResponse(pricing, metaList);
    }

    public List<BusinessPricingResponse> listByBusinessId(Long businessId) {
        return pricingDao.findByBusinessId(businessId).stream()
                .map(p -> {
                    var meta = metadataDao.findBusinessPricingMetadata(p.getId());
                    return DtoMapper.toBusinessPricingResponse(p, meta);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public BusinessPricingResponse update(Long id, CreateBusinessPricingRequest req) {
        var existing = pricingDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business pricing not found: " + id));
        var updated = existing.toBuilder()
                .pricingModel(req.getPricingModel())
                .currency(req.getCurrency())
                .basePrice(req.getBasePrice())
                .pricePerUnit(req.getPricePerUnit())
                .minPrice(req.getMinPrice())
                .maxPrice(req.getMaxPrice())
                .build();
        pricingDao.update(updated);
        metadataDao.deleteBusinessPricingMetadata(id);
        var metadata = DtoMapper.toKeyValues(req.getMetadata());
        metadataDao.insertBusinessPricingMetadata(id, metadata);
        var metaList = metadataDao.findBusinessPricingMetadata(id);
        return DtoMapper.toBusinessPricingResponse(updated, metaList);
    }

    @Transactional
    public void delete(Long id) {
        if (!pricingDao.findById(id).isPresent()) {
            throw new ResourceNotFoundException("Business pricing not found: " + id);
        }
        metadataDao.deleteBusinessPricingMetadata(id);
        pricingDao.deleteById(id);
    }
}
