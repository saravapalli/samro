package com.samro.dao;

import com.samro.domain.Event;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

@Repository
public class EventDao {
    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<Event> ROW_MAPPER = (rs, i) -> Event.builder()
            .id(rs.getLong("id"))
            .userId(rs.getLong("user_id"))
            .eventTypeId(rs.getLong("event_type_id"))
            .title(rs.getString("title"))
            .location(rs.getString("location"))
            .budget(rs.getBigDecimal("budget"))
            .guestCount(rs.getObject("guest_count") != null ? rs.getInt("guest_count") : null)
            .eventDate(rs.getDate("event_date") != null ? rs.getDate("event_date").toLocalDate() : null)
            .status(rs.getString("status"))
            .createdAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toInstant() : null)
            .updatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toInstant() : null)
            .build();

    public EventDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Event insert(Event event) {
        var sql = """
                INSERT INTO event (user_id, event_type_id, title, location, budget, guest_count, event_date, status)
                VALUES (:userId, :eventTypeId, :title, :location, :budget, :guestCount, :eventDate, :status)
                """;
        var params = new MapSqlParameterSource()
                .addValue("userId", event.getUserId())
                .addValue("eventTypeId", event.getEventTypeId())
                .addValue("title", event.getTitle())
                .addValue("location", event.getLocation())
                .addValue("budget", event.getBudget())
                .addValue("guestCount", event.getGuestCount())
                .addValue("eventDate", event.getEventDate() != null ? Date.valueOf(event.getEventDate()) : null)
                .addValue("status", event.getStatus() != null ? event.getStatus() : "draft");
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder);
        return event.toBuilder().id(keyHolder.getKey().longValue()).build();
    }

    public Optional<Event> findById(Long id) {
        var sql = "SELECT * FROM event WHERE id = :id";
        return jdbc.query(sql, new MapSqlParameterSource("id", id), ROW_MAPPER).stream().findFirst();
    }

    public List<Event> findByUserId(Long userId) {
        var sql = "SELECT * FROM event WHERE user_id = :userId";
        return jdbc.query(sql, new MapSqlParameterSource("userId", userId), ROW_MAPPER);
    }

    public void update(Event event) {
        var sql = """
                UPDATE event SET title = :title, location = :location, budget = :budget,
                guest_count = :guestCount, event_date = :eventDate, status = :status
                WHERE id = :id
                """;
        var params = new MapSqlParameterSource()
                .addValue("id", event.getId())
                .addValue("title", event.getTitle())
                .addValue("location", event.getLocation())
                .addValue("budget", event.getBudget())
                .addValue("guestCount", event.getGuestCount())
                .addValue("eventDate", event.getEventDate() != null ? Date.valueOf(event.getEventDate()) : null)
                .addValue("status", event.getStatus());
        jdbc.update(sql, params);
    }

    public void deleteById(Long id) {
        jdbc.update("DELETE FROM event WHERE id = :id", new MapSqlParameterSource("id", id));
    }
}
