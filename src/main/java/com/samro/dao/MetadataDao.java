package com.samro.dao;

import com.samro.domain.KeyValue;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MetadataDao {
    private final NamedParameterJdbcTemplate jdbc;

    public MetadataDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insertEventMetadata(Long eventId, List<KeyValue> metadata) {
        if (metadata == null || metadata.isEmpty()) return;
        var sql = "INSERT INTO event_metadata (event_id, `key`, value) VALUES (:eventId, :key, :value)";
        for (var kv : metadata) {
            jdbc.update(sql, new MapSqlParameterSource()
                    .addValue("eventId", eventId)
                    .addValue("key", kv.getKey())
                    .addValue("value", kv.getValue()));
        }
    }

    public void deleteEventMetadata(Long eventId) {
        jdbc.update("DELETE FROM event_metadata WHERE event_id = :eventId", new MapSqlParameterSource("eventId", eventId));
    }

    public List<KeyValue> findEventMetadata(Long eventId) {
        var sql = "SELECT `key`, value FROM event_metadata WHERE event_id = :eventId";
        return jdbc.query(sql, new MapSqlParameterSource("eventId", eventId),
                (rs, i) -> new KeyValue(rs.getString("key"), rs.getString("value")));
    }

    public void insertEventRequirementMetadata(Long requirementId, List<KeyValue> metadata) {
        if (metadata == null || metadata.isEmpty()) return;
        var sql = "INSERT INTO event_requirement_metadata (event_requirement_id, `key`, value) VALUES (:reqId, :key, :value)";
        for (var kv : metadata) {
            jdbc.update(sql, new MapSqlParameterSource()
                    .addValue("reqId", requirementId)
                    .addValue("key", kv.getKey())
                    .addValue("value", kv.getValue()));
        }
    }

    public void deleteEventRequirementMetadata(Long requirementId) {
        jdbc.update("DELETE FROM event_requirement_metadata WHERE event_requirement_id = :reqId", new MapSqlParameterSource("reqId", requirementId));
    }

    public List<KeyValue> findEventRequirementMetadata(Long requirementId) {
        var sql = "SELECT `key`, value FROM event_requirement_metadata WHERE event_requirement_id = :reqId";
        return jdbc.query(sql, new MapSqlParameterSource("reqId", requirementId),
                (rs, i) -> new KeyValue(rs.getString("key"), rs.getString("value")));
    }

    public void insertBusinessMetadata(Long businessId, List<KeyValue> metadata) {
        if (metadata == null || metadata.isEmpty()) return;
        var sql = "INSERT INTO business_metadata (business_id, `key`, value) VALUES (:businessId, :key, :value)";
        for (var kv : metadata) {
            jdbc.update(sql, new MapSqlParameterSource()
                    .addValue("businessId", businessId)
                    .addValue("key", kv.getKey())
                    .addValue("value", kv.getValue()));
        }
    }

    public void deleteBusinessMetadata(Long businessId) {
        jdbc.update("DELETE FROM business_metadata WHERE business_id = :businessId", new MapSqlParameterSource("businessId", businessId));
    }

    public List<KeyValue> findBusinessMetadata(Long businessId) {
        var sql = "SELECT `key`, value FROM business_metadata WHERE business_id = :businessId";
        return jdbc.query(sql, new MapSqlParameterSource("businessId", businessId),
                (rs, i) -> new KeyValue(rs.getString("key"), rs.getString("value")));
    }

    public void insertBusinessPricingMetadata(Long pricingId, List<KeyValue> metadata) {
        if (metadata == null || metadata.isEmpty()) return;
        var sql = "INSERT INTO business_pricing_metadata (business_pricing_id, `key`, value) VALUES (:pricingId, :key, :value)";
        for (var kv : metadata) {
            jdbc.update(sql, new MapSqlParameterSource()
                    .addValue("pricingId", pricingId)
                    .addValue("key", kv.getKey())
                    .addValue("value", kv.getValue()));
        }
    }

    public void deleteBusinessPricingMetadata(Long pricingId) {
        jdbc.update("DELETE FROM business_pricing_metadata WHERE business_pricing_id = :pricingId", new MapSqlParameterSource("pricingId", pricingId));
    }

    public List<KeyValue> findBusinessPricingMetadata(Long pricingId) {
        var sql = "SELECT `key`, value FROM business_pricing_metadata WHERE business_pricing_id = :pricingId";
        return jdbc.query(sql, new MapSqlParameterSource("pricingId", pricingId),
                (rs, i) -> new KeyValue(rs.getString("key"), rs.getString("value")));
    }
}
