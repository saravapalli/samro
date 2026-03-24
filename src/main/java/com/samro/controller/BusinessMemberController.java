package com.samro.controller;

import com.samro.dto.request.AddBusinessMemberRequest;
import com.samro.dto.response.BusinessMemberResponse;
import com.samro.service.BusinessMemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/businesses")
public class BusinessMemberController {
    private final BusinessMemberService memberService;

    public BusinessMemberController(BusinessMemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping("/{businessId}/members")
    public ResponseEntity<BusinessMemberResponse> addMember(
            @PathVariable Long businessId,
            @Valid @RequestBody AddBusinessMemberRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(memberService.addMember(businessId, req));
    }

    @GetMapping("/{businessId}/members")
    public List<BusinessMemberResponse> list(@PathVariable Long businessId) {
        return memberService.listByBusinessId(businessId);
    }

    @DeleteMapping("/{businessId}/members/{userId}")
    public ResponseEntity<Void> removeMember(@PathVariable Long businessId, @PathVariable Long userId) {
        memberService.removeMember(businessId, userId);
        return ResponseEntity.noContent().build();
    }
}
