package com.samro.service;

import com.samro.dao.BusinessDao;
import com.samro.dao.BusinessMemberDao;
import com.samro.dao.BusinessPricingDao;
import com.samro.dao.LeadDao;
import com.samro.dao.MatchResultDao;
import com.samro.dao.MetadataDao;
import com.samro.domain.Business;
import com.samro.dto.request.CreateBusinessRequest;
import com.samro.dto.request.UpdateBusinessRequest;
import com.samro.dto.response.BusinessResponse;
import com.samro.dto.response.PageResponse;
import com.samro.exception.ResourceNotFoundException;
import com.samro.mapper.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BusinessService {
    private final BusinessDao businessDao;
    private final MetadataDao metadataDao;
    private final BusinessPricingDao pricingDao;
    private final BusinessMemberDao memberDao;
    private final MatchResultDao matchResultDao;
    private final LeadDao leadDao;

    public BusinessService(BusinessDao businessDao, MetadataDao metadataDao, BusinessPricingDao pricingDao,
                          BusinessMemberDao memberDao, MatchResultDao matchResultDao, LeadDao leadDao) {
        this.businessDao = businessDao;
        this.metadataDao = metadataDao;
        this.pricingDao = pricingDao;
        this.memberDao = memberDao;
        this.matchResultDao = matchResultDao;
        this.leadDao = leadDao;
    }

    @Transactional
    public BusinessResponse create(CreateBusinessRequest req) {
        var business = Business.builder()
                .businessTypeId(req.getBusinessTypeId())
                .name(req.getName())
                .description(req.getDescription())
                .location(req.getLocation())
                .rating(req.getRating())
                .build();
        business = businessDao.insert(business);
        var metadata = DtoMapper.toKeyValues(req.getMetadata());
        metadataDao.insertBusinessMetadata(business.getId(), metadata);
        var metaList = metadataDao.findBusinessMetadata(business.getId());
        return DtoMapper.toBusinessResponse(business, metaList);
    }

    public BusinessResponse getById(Long id) {
        var business = businessDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found: " + id));
        var metadata = metadataDao.findBusinessMetadata(id);
        return DtoMapper.toBusinessResponse(business, metadata);
    }

    public PageResponse<BusinessResponse> list(Long businessTypeId, String location, BigDecimal minRating, Integer page, Integer size) {
        var businesses = businessDao.findAll(businessTypeId, location, minRating);
        var total = businesses.size();
        var pageSize = size != null && size > 0 ? Math.min(size, 100) : 20;
        var pageNum = page != null && page >= 0 ? page : 0;
        var from = Math.min(pageNum * pageSize, total);
        var to = Math.min(from + pageSize, total);
        var content = businesses.subList(from, to).stream()
                .map(b -> {
                    var meta = metadataDao.findBusinessMetadata(b.getId());
                    return DtoMapper.toBusinessResponse(b, meta);
                })
                .collect(Collectors.toList());
        return PageResponse.<BusinessResponse>builder()
                .content(content)
                .totalElements(total)
                .totalPages((int) Math.ceil((double) total / pageSize))
                .size(pageSize)
                .number(pageNum)
                .build();
    }

    @Transactional
    public BusinessResponse update(Long id, UpdateBusinessRequest req) {
        var existing = businessDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found: " + id));
        var updated = existing.toBuilder()
                .name(req.getName())
                .description(req.getDescription())
                .location(req.getLocation())
                .rating(req.getRating())
                .build();
        businessDao.update(updated);
        metadataDao.deleteBusinessMetadata(id);
        var metadata = DtoMapper.toKeyValues(req.getMetadata());
        metadataDao.insertBusinessMetadata(id, metadata);
        var metaList = metadataDao.findBusinessMetadata(id);
        return DtoMapper.toBusinessResponse(updated, metaList);
    }

    @Transactional
    public void delete(Long id) {
        if (!businessDao.findById(id).isPresent()) {
            throw new ResourceNotFoundException("Business not found: " + id);
        }
        pricingDao.findByBusinessId(id).forEach(p -> metadataDao.deleteBusinessPricingMetadata(p.getId()));
        pricingDao.deleteByBusinessId(id);
        memberDao.deleteByBusinessId(id);
        matchResultDao.deleteByBusinessId(id);
        leadDao.deleteByBusinessId(id);
        metadataDao.deleteBusinessMetadata(id);
        businessDao.deleteById(id);
    }
}
