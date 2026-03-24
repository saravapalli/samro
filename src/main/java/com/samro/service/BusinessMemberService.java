package com.samro.service;

import com.samro.dao.BusinessDao;
import com.samro.dao.BusinessMemberDao;
import com.samro.domain.BusinessMember;
import com.samro.dto.request.AddBusinessMemberRequest;
import com.samro.dto.response.BusinessMemberResponse;
import com.samro.exception.ResourceNotFoundException;
import com.samro.mapper.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BusinessMemberService {
    private final BusinessMemberDao memberDao;
    private final BusinessDao businessDao;

    public BusinessMemberService(BusinessMemberDao memberDao, BusinessDao businessDao) {
        this.memberDao = memberDao;
        this.businessDao = businessDao;
    }

    @Transactional
    public BusinessMemberResponse addMember(Long businessId, AddBusinessMemberRequest req) {
        if (!businessDao.findById(businessId).isPresent()) {
            throw new ResourceNotFoundException("Business not found: " + businessId);
        }
        var member = BusinessMember.builder()
                .businessId(businessId)
                .userId(req.getUserId())
                .role(req.getRole() != null ? req.getRole() : "owner")
                .build();
        member = memberDao.insert(member);
        return DtoMapper.toBusinessMemberResponse(member);
    }

    public List<BusinessMemberResponse> listByBusinessId(Long businessId) {
        return memberDao.findByBusinessId(businessId).stream()
                .map(DtoMapper::toBusinessMemberResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void removeMember(Long businessId, Long userId) {
        memberDao.deleteByBusinessIdAndUserId(businessId, userId);
    }
}
