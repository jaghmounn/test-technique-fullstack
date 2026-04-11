package com.tendanz.pricing.repository;

import com.tendanz.pricing.entity.PricingRule;
import com.tendanz.pricing.entity.Product;
import com.tendanz.pricing.entity.Quote;
import com.tendanz.pricing.entity.Zone;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;

/**
 * Repository for Quote entity.
 * Provides database operations for quotes.
 *
 * TODO: Add custom query methods:
 * - findByClientName(String clientName)
 * - findByProductId(Long productId)
 * - A custom @Query to find quotes with finalPrice above a given threshold
 *
 * Hint: Spring Data JPA can derive queries from method names.
 * For more complex queries, use @Query with JPQL.
 */
@Repository
public interface QuoteRepository extends JpaRepository<Quote, Long> {

    /**
     * Find quotes by client name.
     *
     * @param clientName the client name to search for
     * @return list of quotes for the specified client
     */
    List<Quote> findByClientName(String clientName);

    /**
     * Find quotes by product ID.
     *
     * @param productId the product ID
     * @return list of quotes for the specified product
     */
    List<Quote> findByProductId(Long productId);

    /**
     * Find quotes with final price above a given threshold.
     *
     * @param minPrice the minimum price threshold
     * @return list of quotes with finalPrice >= minPrice, ordered by price descending
     */
    @Query("SELECT q FROM Quote q WHERE q.finalPrice >= :minPrice ORDER BY q.finalPrice DESC")
    List<Quote> findByFinalPriceAbove(@Param("minPrice") BigDecimal minPrice);   

}