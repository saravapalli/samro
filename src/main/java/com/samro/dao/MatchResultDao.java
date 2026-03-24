package com.samro.dao;

import com.samro.domain.MatchResult;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MatchResultDao {
    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<MatchResult> ROW_MAPPER = (rs, i) -> MatchResult.builder()
            .id(rs.getLong("id"))
            .eventId(rs.getLong("event_id"))
            .eventRequirementId(rs.getLong("event_requirement_id"))
            .businessId(rs.getLong("business_id"))
            .matchScore(rs.getBigDecimal("match_score"))
            .estimatedPrice(rs.getBigDecimal("estimated_price"))
            .reasoning(rs.getString("reasoning"))
            .status(rs.getString("status"))
            .createdAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toInstant() : null)
            .build();

    public MatchResultDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public MatchResult insert(MatchResult match) {
        var sql = """
                INSERT INTO match_result (event_id, event_requirement_id, business_id, match_score, estimated_price, reasoning, status)
                VALUES (:eventId, :eventRequirementId, :businessId, :matchScore, :estimatedPrice, :reasoning, :status)
                """;
        var params = new MapSqlParameterSource()
                .addValue("eventId", match.getEventId())
                .addValue("eventRequirementId", match.getEventRequirementId())
                .addValue("businessId", match.getBusinessId())
                .addValue("matchScore", match.getMatchScore())
                .addValue("estimatedPrice", match.getEstimatedPrice())
                .addValue("reasoning", match.getReasoning())
                .addValue("status", match.getStatus() != null ? match.getStatus() : "suggested");
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder);
        return match.toBuilder().id(keyHolder.getKey().longValue()).build();
    }

    public List<MatchResult> findByRequirementId(Long requirementId) {
        var sql = "SELECT * FROM match_result WHERE event_requirement_id = :reqId";
        return jdbc.query(sql, new MapSqlParameterSource("reqId", requirementId), ROW_MAPPER);
    }

    public List<MatchResult> findByEventId(Long eventId) {
        var sql = "SELECT * FROM match_result WHERE event_id = :eventId";
        return jdbc.query(sql, new MapSqlParameterSource("eventId", eventId), ROW_MAPPER);
    }

    public java.util.Optional<MatchResult> findById(Long id) {
        var sql = "SELECT * FROM match_result WHERE id = :id";
        return jdbc.query(sql, new MapSqlParameterSource("id", id), ROW_MAPPER).stream().findFirst();
    }

    public void updateStatus(Long id, String status) {
        var sql = "UPDATE match_result SET status = :status WHERE id = :id";
        jdbc.update(sql, new MapSqlParameterSource().addValue("id", id).addValue("status", status));
    }

    public void deleteByEventId(Long eventId) {
        jdbc.update("DELETE FROM match_result WHERE event_id = :eventId", new MapSqlParameterSource("eventId", eventId));
    }

    public void deleteByBusinessId(Long businessId) {
        jdbc.update("DELETE FROM match_result WHERE business_id = :businessId", new MapSqlParameterSource("businessId", businessId));
    }
}
