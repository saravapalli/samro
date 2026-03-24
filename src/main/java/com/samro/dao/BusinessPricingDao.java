package com.samro.dao;

import com.samro.domain.BusinessPricing;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class BusinessPricingDao {
    private final NamedParameterJdbcTemplate jdbc;

    private static final RowMapper<BusinessPricing> ROW_MAPPER = (rs, i) -> BusinessPricing.builder()
            .id(rs.getLong("id"))
            .businessId(rs.getLong("business_id"))
            .pricingModel(rs.getString("pricing_model"))
            .currency(rs.getString("currency"))
            .basePrice(rs.getBigDecimal("base_price"))
            .pricePerUnit(rs.getBigDecimal("price_per_unit"))
            .minPrice(rs.getBigDecimal("min_price"))
            .maxPrice(rs.getBigDecimal("max_price"))
            .createdAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toInstant() : null)
            .updatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toInstant() : null)
            .build();

    public BusinessPricingDao(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public BusinessPricing insert(BusinessPricing pricing) {
        var sql = """
                INSERT INTO business_pricing (business_id, pricing_model, currency, base_price, price_per_unit, min_price, max_price)
                VALUES (:businessId, :pricingModel, :currency, :basePrice, :pricePerUnit, :minPrice, :maxPrice)
                """;
        var params = new MapSqlParameterSource()
                .addValue("businessId", pricing.getBusinessId())
                .addValue("pricingModel", pricing.getPricingModel())
                .addValue("currency", pricing.getCurrency() != null ? pricing.getCurrency() : "USD")
                .addValue("basePrice", pricing.getBasePrice())
                .addValue("pricePerUnit", pricing.getPricePerUnit())
                .addValue("minPrice", pricing.getMinPrice())
                .addValue("maxPrice", pricing.getMaxPrice());
        var keyHolder = new GeneratedKeyHolder();
        jdbc.update(sql, params, keyHolder);
        return pricing.toBuilder().id(keyHolder.getKey().longValue()).build();
    }

    public Optional<BusinessPricing> findById(Long id) {
        var sql = "SELECT * FROM business_pricing WHERE id = :id";
        return jdbc.query(sql, new MapSqlParameterSource("id", id), ROW_MAPPER).stream().findFirst();
    }

    public List<BusinessPricing> findByBusinessId(Long businessId) {
        var sql = "SELECT * FROM business_pricing WHERE business_id = :businessId";
        return jdbc.query(sql, new MapSqlParameterSource("businessId", businessId), ROW_MAPPER);
    }

    public void update(BusinessPricing pricing) {
        var sql = """
                UPDATE business_pricing SET pricing_model = :pricingModel, currency = :currency,
                base_price = :basePrice, price_per_unit = :pricePerUnit, min_price = :minPrice, max_price = :maxPrice
                WHERE id = :id
                """;
        var params = new MapSqlParameterSource()
                .addValue("id", pricing.getId())
                .addValue("pricingModel", pricing.getPricingModel())
                .addValue("currency", pricing.getCurrency())
                .addValue("basePrice", pricing.getBasePrice())
                .addValue("pricePerUnit", pricing.getPricePerUnit())
                .addValue("minPrice", pricing.getMinPrice())
                .addValue("maxPrice", pricing.getMaxPrice());
        jdbc.update(sql, params);
    }

    public void deleteById(Long id) {
        jdbc.update("DELETE FROM business_pricing WHERE id = :id", new MapSqlParameterSource("id", id));
    }

    public void deleteByBusinessId(Long businessId) {
        jdbc.update("DELETE FROM business_pricing WHERE business_id = :businessId", new MapSqlParameterSource("businessId", businessId));
    }
}
