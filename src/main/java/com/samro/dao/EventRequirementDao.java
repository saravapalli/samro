package com.samro.dao;

import com.samro.domain.EventRequirement;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class EventRequirementDao {
    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<EventRequirement> ROW_MAPPER = (rs, i) -> EventRequirement.builder()
            .id(rs.getLong("id"))
            .eventId(rs.getLong("event_id"))
            .businessTypeId(rs.getLong("business_type_id"))
            .title(rs.getString("title"))
            .budgetAllocated(rs.getBigDecimal("budget_allocated"))
            .status(rs.getString("status"))
            .createdAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toInstant() : null)
            .updatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toInstant() : null)
            .build();

    public EventRequirementDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public EventRequirement insert(EventRequirement req) {
        var sql = """
                INSERT INTO event_requirement (event_id, business_type_id, title, budget_allocated, status)
                VALUES (:eventId, :businessTypeId, :title, :budgetAllocated, :status)
                """;
        var params = new MapSqlParameterSource()
                .addValue("eventId", req.getEventId())
                .addValue("businessTypeId", req.getBusinessTypeId())
                .addValue("title", req.getTitle())
                .addValue("budgetAllocated", req.getBudgetAllocated())
                .addValue("status", req.getStatus() != null ? req.getStatus() : "open");
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder);
        return req.toBuilder().id(keyHolder.getKey().longValue()).build();
    }

    public Optional<EventRequirement> findById(Long id) {
        var sql = "SELECT * FROM event_requirement WHERE id = :id";
        return jdbc.query(sql, new MapSqlParameterSource("id", id), ROW_MAPPER).stream().findFirst();
    }

    public List<EventRequirement> findByEventId(Long eventId) {
        var sql = "SELECT * FROM event_requirement WHERE event_id = :eventId";
        return jdbc.query(sql, new MapSqlParameterSource("eventId", eventId), ROW_MAPPER);
    }

    public void update(EventRequirement req) {
        var sql = """
                UPDATE event_requirement SET business_type_id = :businessTypeId, title = :title,
                budget_allocated = :budgetAllocated, status = :status WHERE id = :id
                """;
        var params = new MapSqlParameterSource()
                .addValue("id", req.getId())
                .addValue("businessTypeId", req.getBusinessTypeId())
                .addValue("title", req.getTitle())
                .addValue("budgetAllocated", req.getBudgetAllocated())
                .addValue("status", req.getStatus());
        jdbc.update(sql, params);
    }

    public void deleteById(Long id) {
        jdbc.update("DELETE FROM event_requirement WHERE id = :id", new MapSqlParameterSource("id", id));
    }

    public boolean existsByEventIdAndBusinessTypeId(Long eventId, Long businessTypeId) {
        var sql = "SELECT COUNT(*) FROM event_requirement WHERE event_id = :eventId AND business_type_id = :businessTypeId";
        var params = new MapSqlParameterSource().addValue("eventId", eventId).addValue("businessTypeId", businessTypeId);
        Integer count = jdbc.queryForObject(sql, params, Integer.class);
        return count != null && count > 0;
    }
}
