package com.samro.dao;

import com.samro.domain.BusinessMember;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class BusinessMemberDao {
    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<BusinessMember> ROW_MAPPER = (rs, i) -> BusinessMember.builder()
            .id(rs.getLong("id"))
            .businessId(rs.getLong("business_id"))
            .userId(rs.getLong("user_id"))
            .role(rs.getString("role"))
            .createdAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toInstant() : null)
            .build();

    public BusinessMemberDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public BusinessMember insert(BusinessMember member) {
        var sql = "INSERT INTO business_member (business_id, user_id, role) VALUES (:businessId, :userId, :role)";
        var params = new MapSqlParameterSource()
                .addValue("businessId", member.getBusinessId())
                .addValue("userId", member.getUserId())
                .addValue("role", member.getRole() != null ? member.getRole() : "owner");
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder);
        return member.toBuilder().id(keyHolder.getKey().longValue()).build();
    }

    public List<BusinessMember> findByBusinessId(Long businessId) {
        var sql = "SELECT * FROM business_member WHERE business_id = :businessId";
        return jdbc.query(sql, new MapSqlParameterSource("businessId", businessId), ROW_MAPPER);
    }

    public void deleteByBusinessIdAndUserId(Long businessId, Long userId) {
        var sql = "DELETE FROM business_member WHERE business_id = :businessId AND user_id = :userId";
        jdbc.update(sql, new MapSqlParameterSource().addValue("businessId", businessId).addValue("userId", userId));
    }

    public void deleteByBusinessId(Long businessId) {
        jdbc.update("DELETE FROM business_member WHERE business_id = :businessId", new MapSqlParameterSource("businessId", businessId));
    }
}
