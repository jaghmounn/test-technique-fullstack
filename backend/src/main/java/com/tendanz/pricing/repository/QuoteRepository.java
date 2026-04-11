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


@Repository
public interface QuoteRepository extends JpaRepository<Quote, Long> {

      // Find quotes by client name
    List<Quote> findByClientName(String clientName);

      // Find quotes by Product ID
    List<Quote> findByProductId(Long productId);

     // Find quotes with final price above a given threshold. 
    @Query("SELECT q FROM Quote q WHERE q.finalPrice >= :minPrice ORDER BY q.finalPrice DESC")
    List<Quote> findByFinalPriceAbove(@Param("minPrice") BigDecimal minPrice);   

}