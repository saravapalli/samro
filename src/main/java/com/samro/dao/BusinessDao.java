package com.samro.dao;

import com.samro.domain.Business;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class BusinessDao {
    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<Business> ROW_MAPPER = (rs, i) -> Business.builder()
            .id(rs.getLong("id"))
            .businessTypeId(rs.getLong("business_type_id"))
            .name(rs.getString("name"))
            .description(rs.getString("description"))
            .location(rs.getString("location"))
            .rating(rs.getBigDecimal("rating"))
            .createdAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toInstant() : null)
            .updatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toInstant() : null)
            .build();

    public BusinessDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Business insert(Business business) {
        var sql = """
                INSERT INTO business (business_type_id, name, description, location, rating)
                VALUES (:businessTypeId, :name, :description, :location, :rating)
                """;
        var params = new MapSqlParameterSource()
                .addValue("businessTypeId", business.getBusinessTypeId())
                .addValue("name", business.getName())
                .addValue("description", business.getDescription())
                .addValue("location", business.getLocation())
                .addValue("rating", business.getRating());
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder);
        return business.toBuilder().id(keyHolder.getKey().longValue()).build();
    }

    public Optional<Business> findById(Long id) {
        var sql = "SELECT * FROM business WHERE id = :id";
        return jdbc.query(sql, new MapSqlParameterSource("id", id), ROW_MAPPER).stream().findFirst();
    }

    public List<Business> findAll(Long businessTypeId, String location, java.math.BigDecimal minRating) {
        var sql = new StringBuilder("SELECT * FROM business WHERE 1=1");
        var params = new MapSqlParameterSource();
        if (businessTypeId != null) {
            sql.append(" AND business_type_id = :businessTypeId");
            params.addValue("businessTypeId", businessTypeId);
        }
        if (location != null && !location.isBlank()) {
            sql.append(" AND location = :location");
            params.addValue("location", location);
        }
        if (minRating != null) {
            sql.append(" AND rating >= :minRating");
            params.addValue("minRating", minRating);
        }
        return jdbc.query(sql.toString(), params, ROW_MAPPER);
    }

    public void update(Business business) {
        var sql = """
                UPDATE business SET name = :name, description = :description, location = :location, rating = :rating
                WHERE id = :id
                """;
        var params = new MapSqlParameterSource()
                .addValue("id", business.getId())
                .addValue("name", business.getName())
                .addValue("description", business.getDescription())
                .addValue("location", business.getLocation())
                .addValue("rating", business.getRating());
        jdbc.update(sql, params);
    }

    public void deleteById(Long id) {
        jdbc.update("DELETE FROM business WHERE id = :id", new MapSqlParameterSource("id", id));
    }

    public List<Business> findByBusinessTypeId(Long businessTypeId) {
        var sql = "SELECT * FROM business WHERE business_type_id = :businessTypeId";
        return jdbc.query(sql, new MapSqlParameterSource("businessTypeId", businessTypeId), ROW_MAPPER);
    }
}
