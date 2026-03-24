package com.samro.dao;

import com.samro.domain.User;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UserDao {
    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<User> ROW_MAPPER = (rs, i) -> User.builder()
            .id(rs.getLong("id"))
            .name(rs.getString("name"))
            .email(rs.getString("email"))
            .passwordHash(rs.getString("password_hash"))
            .userType(rs.getString("user_type"))
            .status(rs.getString("status"))
            .location(rs.getString("location"))
            .createdAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toInstant() : null)
            .updatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toInstant() : null)
            .build();

    public UserDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public User insert(User user) {
        var sql = """
                INSERT INTO `user` (name, email, password_hash, user_type, status, location)
                VALUES (:name, :email, :passwordHash, :userType, :status, :location)
                """;
        var params = new MapSqlParameterSource()
                .addValue("name", user.getName())
                .addValue("email", user.getEmail())
                .addValue("passwordHash", user.getPasswordHash())
                .addValue("userType", user.getUserType() != null ? user.getUserType() : "customer")
                .addValue("status", user.getStatus() != null ? user.getStatus() : "active")
                .addValue("location", user.getLocation());
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder);
        return user.toBuilder().id(keyHolder.getKey().longValue()).build();
    }

    public Optional<User> findById(Long id) {
        var sql = "SELECT * FROM `user` WHERE id = :id";
        return jdbc.query(sql, new MapSqlParameterSource("id", id), ROW_MAPPER).stream().findFirst();
    }

    public List<User> findAll(String userType, String status) {
        var sql = new StringBuilder("SELECT * FROM `user` WHERE 1=1");
        var params = new MapSqlParameterSource();
        if (userType != null) {
            sql.append(" AND user_type = :userType");
            params.addValue("userType", userType);
        }
        if (status != null) {
            sql.append(" AND status = :status");
            params.addValue("status", status);
        }
        return jdbc.query(sql.toString(), params, ROW_MAPPER);
    }

    public Optional<User> findByEmail(String email) {
        var sql = "SELECT * FROM `user` WHERE email = :email";
        return jdbc.query(sql, new MapSqlParameterSource("email", email), ROW_MAPPER).stream().findFirst();
    }
}
