package com.samro.dao;

import com.samro.domain.Lead;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class LeadDao {
    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<Lead> ROW_MAPPER = (rs, i) -> Lead.builder()
            .id(rs.getLong("id"))
            .eventId(rs.getLong("event_id"))
            .eventRequirementId(rs.getObject("event_requirement_id") != null ? rs.getLong("event_requirement_id") : null)
            .businessId(rs.getLong("business_id"))
            .userId(rs.getLong("user_id"))
            .status(rs.getString("status"))
            .message(rs.getString("message"))
            .createdAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toInstant() : null)
            .updatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toInstant() : null)
            .build();

    public LeadDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Lead insert(Lead lead) {
        var sql = """
                INSERT INTO lead (event_id, event_requirement_id, business_id, user_id, status, message)
                VALUES (:eventId, :eventRequirementId, :businessId, :userId, :status, :message)
                """;
        var params = new MapSqlParameterSource()
                .addValue("eventId", lead.getEventId())
                .addValue("eventRequirementId", lead.getEventRequirementId())
                .addValue("businessId", lead.getBusinessId())
                .addValue("userId", lead.getUserId())
                .addValue("status", lead.getStatus() != null ? lead.getStatus() : "sent")
                .addValue("message", lead.getMessage());
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder);
        return lead.toBuilder().id(keyHolder.getKey().longValue()).build();
    }

    public Optional<Lead> findById(Long id) {
        var sql = "SELECT * FROM lead WHERE id = :id";
        return jdbc.query(sql, new MapSqlParameterSource("id", id), ROW_MAPPER).stream().findFirst();
    }

    public List<Lead> findByEventId(Long eventId) {
        var sql = "SELECT * FROM lead WHERE event_id = :eventId";
        return jdbc.query(sql, new MapSqlParameterSource("eventId", eventId), ROW_MAPPER);
    }

    public List<Lead> findByBusinessId(Long businessId) {
        var sql = "SELECT * FROM lead WHERE business_id = :businessId";
        return jdbc.query(sql, new MapSqlParameterSource("businessId", businessId), ROW_MAPPER);
    }

    public void updateStatus(Long id, String status) {
        var sql = "UPDATE lead SET status = :status WHERE id = :id";
        jdbc.update(sql, new MapSqlParameterSource().addValue("id", id).addValue("status", status));
    }

    public void deleteByEventId(Long eventId) {
        jdbc.update("DELETE FROM lead WHERE event_id = :eventId", new MapSqlParameterSource("eventId", eventId));
    }

    public void deleteByBusinessId(Long businessId) {
        jdbc.update("DELETE FROM lead WHERE business_id = :businessId", new MapSqlParameterSource("businessId", businessId));
    }
}
