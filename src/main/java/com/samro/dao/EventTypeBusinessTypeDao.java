package com.samro.dao;

import com.samro.domain.EventTypeBusinessType;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class EventTypeBusinessTypeDao {
    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<EventTypeBusinessType> ROW_MAPPER = (rs, i) -> EventTypeBusinessType.builder()
            .id(rs.getLong("id"))
            .eventTypeId(rs.getLong("event_type_id"))
            .businessTypeId(rs.getLong("business_type_id"))
            .isRequired(rs.getBoolean("is_required"))
            .priorityWeight(rs.getInt("priority_weight"))
            .createdAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toInstant() : null)
            .build();

    public EventTypeBusinessTypeDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public EventTypeBusinessType insert(EventTypeBusinessType mapping) {
        var sql = """
                INSERT INTO event_type_business_type (event_type_id, business_type_id, is_required, priority_weight)
                VALUES (:eventTypeId, :businessTypeId, :isRequired, :priorityWeight)
                """;
        var params = new MapSqlParameterSource()
                .addValue("eventTypeId", mapping.getEventTypeId())
                .addValue("businessTypeId", mapping.getBusinessTypeId())
                .addValue("isRequired", mapping.getIsRequired() != null ? mapping.getIsRequired() : true)
                .addValue("priorityWeight", mapping.getPriorityWeight() != null ? mapping.getPriorityWeight() : 1);
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder);
        return mapping.toBuilder().id(keyHolder.getKey().longValue()).build();
    }

    public List<EventTypeBusinessType> findByEventTypeId(Long eventTypeId) {
        var sql = "SELECT * FROM event_type_business_type WHERE event_type_id = :eventTypeId";
        return jdbc.query(sql, new MapSqlParameterSource("eventTypeId", eventTypeId), ROW_MAPPER);
    }

    public Optional<EventTypeBusinessType> findById(Long id) {
        var sql = "SELECT * FROM event_type_business_type WHERE id = :id";
        return jdbc.query(sql, new MapSqlParameterSource("id", id), ROW_MAPPER).stream().findFirst();
    }
}
