package com.samro.dao;

import com.samro.domain.BusinessType;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class BusinessTypeDao {
    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<BusinessType> ROW_MAPPER = (rs, i) -> BusinessType.builder()
            .id(rs.getLong("id"))
            .name(rs.getString("name"))
            .description(rs.getString("description"))
            .build();

    public BusinessTypeDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public BusinessType insert(BusinessType businessType) {
        var sql = "INSERT INTO business_type (name, description) VALUES (:name, :description)";
        var params = new MapSqlParameterSource()
                .addValue("name", businessType.getName())
                .addValue("description", businessType.getDescription());
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder);
        return businessType.toBuilder().id(keyHolder.getKey().longValue()).build();
    }

    public List<BusinessType> findAll() {
        return jdbc.query("SELECT * FROM business_type", ROW_MAPPER);
    }

    public Optional<BusinessType> findById(Long id) {
        var sql = "SELECT * FROM business_type WHERE id = :id";
        return jdbc.query(sql, new MapSqlParameterSource("id", id), ROW_MAPPER).stream().findFirst();
    }
}
