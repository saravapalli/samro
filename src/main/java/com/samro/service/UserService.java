package com.samro.service;

import com.samro.dao.UserDao;
import com.samro.domain.User;
import com.samro.dto.request.CreateUserRequest;
import com.samro.dto.response.PageResponse;
import com.samro.dto.response.UserResponse;
import com.samro.exception.ResourceNotFoundException;
import com.samro.mapper.DtoMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserDao userDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse create(CreateUserRequest req) {
        if (userDao.findByEmail(req.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already registered: " + req.getEmail());
        }
        var user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .userType(req.getUserType() != null ? req.getUserType() : "customer")
                .status("active")
                .location(req.getLocation())
                .build();
        user = userDao.insert(user);
        return DtoMapper.toUserResponse(user);
    }

    public UserResponse getById(Long id) {
        return userDao.findById(id)
                .map(DtoMapper::toUserResponse)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    public PageResponse<UserResponse> list(String userType, String status, Integer page, Integer size) {
        var users = userDao.findAll(userType, status);
        var total = users.size();
        var pageSize = size != null && size > 0 ? Math.min(size, 100) : 20;
        var pageNum = page != null && page >= 0 ? page : 0;
        var from = Math.min(pageNum * pageSize, total);
        var to = Math.min(from + pageSize, total);
        var content = users.subList(from, to).stream().map(DtoMapper::toUserResponse).collect(Collectors.toList());
        return PageResponse.<UserResponse>builder()
                .content(content)
                .totalElements(total)
                .totalPages((int) Math.ceil((double) total / pageSize))
                .size(pageSize)
                .number(pageNum)
                .build();
    }
}
