package com.samro.dao;

import com.samro.domain.EventType;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class EventTypeDao {
    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<EventType> ROW_MAPPER = (rs, i) -> EventType.builder()
            .id(rs.getLong("id"))
            .name(rs.getString("name"))
            .description(rs.getString("description"))
            .build();

    public EventTypeDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public EventType insert(EventType eventType) {
        var sql = "INSERT INTO event_type (name, description) VALUES (:name, :description)";
        var params = new MapSqlParameterSource()
                .addValue("name", eventType.getName())
                .addValue("description", eventType.getDescription());
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder);
        return eventType.toBuilder().id(keyHolder.getKey().longValue()).build();
    }

    public List<EventType> findAll() {
        return jdbc.query("SELECT * FROM event_type", ROW_MAPPER);
    }

    public Optional<EventType> findById(Long id) {
        var sql = "SELECT * FROM event_type WHERE id = :id";
        return jdbc.query(sql, new MapSqlParameterSource("id", id), ROW_MAPPER).stream().findFirst();
    }
}
