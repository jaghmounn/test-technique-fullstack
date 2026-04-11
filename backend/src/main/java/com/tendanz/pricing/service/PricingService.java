package com.tendanz.pricing.service;

import com.tendanz.pricing.dto.QuoteRequest;
import com.tendanz.pricing.dto.QuoteResponse;
import com.tendanz.pricing.entity.PricingRule;
import com.tendanz.pricing.entity.Product;
import com.tendanz.pricing.entity.Quote;
import com.tendanz.pricing.entity.Zone;
import com.tendanz.pricing.enums.AgeCategory;
import com.tendanz.pricing.repository.PricingRuleRepository;
import com.tendanz.pricing.repository.ProductRepository;
import com.tendanz.pricing.repository.QuoteRepository;
import com.tendanz.pricing.repository.ZoneRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Service for handling pricing and quote calculations.
 * Manages the business logic for pricing rules and quote generation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PricingService {

    private final ProductRepository productRepository;
    private final ZoneRepository zoneRepository;
    private final PricingRuleRepository pricingRuleRepository;
    private final QuoteRepository quoteRepository;
    private final ObjectMapper objectMapper;

    /**
     * Calculate a quote based on the provided request.
     *
     * TODO: Implement the calculateQuote method with the following logic:
     * 1. Validate and load the Product from productRepository (throw IllegalArgumentException if not found)
     * 2. Validate and load the Zone from zoneRepository by code (throw IllegalArgumentException if not found)
     * 3. Load the PricingRule for the product from pricingRuleRepository
     * 4. Determine the age category using AgeCategory.fromAge(clientAge)
     * 5. Get the appropriate age factor using getAgeFactor() helper below
     * 6. Calculate: finalPrice = baseRate × ageFactor × zoneRiskCoefficient (rounded to 2 decimals)
     * 7. Build an appliedRules list describing each step of the calculation
     * 8. Create and save a Quote entity with all calculated values
     * 9. Return a QuoteResponse using the mapToResponse() helper below
     *
     * @param request the quote request containing productId, zoneCode, clientName, clientAge
     * @return the calculated quote response
     * @throws IllegalArgumentException if product, zone, or pricing rule not found
     */
    @Transactional
    public QuoteResponse calculateQuote(QuoteRequest request) {
        log.info("Calculating quote for client: {}, age: {}, product: {}, zone: {}",
                request.getClientName(), request.getClientAge(), request.getProductId(), request.getZoneCode());

        // Step 1: Load entities
        Product product = findProduct(request.getProductId());
        Zone zone = findZone(request.getZoneCode());
        PricingRule pricingRule = findPricingRule(product.getId());;

        // Step 2: Determine age category
        AgeCategory ageCategory = AgeCategory.fromAge(request.getClientAge());

        // Step 3: Get age factor
        BigDecimal ageFactor = getAgeFactor(pricingRule, ageCategory);
        
        // Step 4: Get base rate and zone coefficient
        BigDecimal baseRate = pricingRule.getBaseRate();
        BigDecimal zoneCoefficient = zone.getRiskCoefficient();

        // Step 5: Calculate final price
        BigDecimal finalPrice = calculateFinalPrice(baseRate, ageFactor, zoneCoefficient);

        // Step 6: Build applied rules list
        List<String> appliedRules = new ArrayList<>();
        appliedRules.add("Product: " + product.getName());
        appliedRules.add("Base Rate: " + baseRate + " TND");
        appliedRules.add("Age Category: " + ageCategory.name() + " (Age " + request.getClientAge() + ")");
        appliedRules.add("Age Factor: " + ageFactor);
        appliedRules.add("Zone: " + zone.getName() + " (" + zone.getCode() + ")");
        appliedRules.add("Zone Risk Coefficient: " + zoneCoefficient);
        appliedRules.add("Calculation: " + baseRate + " × " + ageFactor + " × " + zoneCoefficient + " = " + finalPrice + " TND");

        String rulesJson = convertRulesToJson(appliedRules);

        // Step 7: Create and save Quote
        Quote quote = Quote.builder()
                .product(product)
                .zone(zone)
                .clientName(request.getClientName())
                .clientAge(request.getClientAge())
                .basePrice(baseRate)
                .finalPrice(finalPrice)
                .appliedRules(rulesJson)
                .build();

        Quote savedQuote = quoteRepository.save(quote);
        log.info("Quote calculated and saved with ID: {}, Final Price: {}", savedQuote.getId(), finalPrice);

        // Step 8: Return response
        return mapToResponse(savedQuote, appliedRules);
    }

       
     // Load Product by ID
    private Product findProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found with id: " + productId));
    }

    
     // Load Zone by code   
    private Zone findZone(String zoneCode) {
        return zoneRepository.findByCode(zoneCode)
                .orElseThrow(() ->
                        new IllegalArgumentException("Zone not found with code: " + zoneCode));
    }

     // Load PricingRule for a product
    private PricingRule findPricingRule(Long productId) {
        return pricingRuleRepository.findByProductId(productId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Pricing rule not found for product id: " + productId));
    }

    /**
     * Get the age factor for a specific age category from a pricing rule.
     * This helper is provided — use it in your calculateQuote implementation.
     *
     * @param pricingRule the pricing rule containing age factors
     * @param ageCategory the age category (YOUNG, ADULT, SENIOR, ELDERLY)
     * @return the appropriate age factor as BigDecimal
     */
    private BigDecimal getAgeFactor(PricingRule pricingRule, AgeCategory ageCategory) {
        return switch (ageCategory) {
            case YOUNG -> pricingRule.getAgeFactorYoung();
            case ADULT -> pricingRule.getAgeFactorAdult();
            case SENIOR -> pricingRule.getAgeFactorSenior();
            case ELDERLY -> pricingRule.getAgeFactorElderly();
        };
    }


    private BigDecimal calculateFinalPrice(
            BigDecimal baseRate,
            BigDecimal ageFactor,
            BigDecimal zoneCoefficient) {

        return baseRate
                .multiply(ageFactor)
                .multiply(zoneCoefficient)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Convert a list of applied rules to a JSON string for storage.
     * This helper is provided — use it in your calculateQuote implementation.
     *
     * @param rules the list of rule descriptions
     * @return the JSON string representation
     */
    private String convertRulesToJson(List<String> rules) {
        try {
            return objectMapper.writeValueAsString(rules);
        } catch (Exception e) {
            log.error("Error converting rules to JSON", e);
            return "[]";
        }
    }

    /**
     * Convert a Quote entity to a QuoteResponse DTO.
     * This helper is provided — use it in your calculateQuote implementation.
     *
     * @param quote the quote entity
     * @param appliedRules the list of applied rules
     * @return the quote response DTO
     */
    private QuoteResponse mapToResponse(Quote quote, List<String> appliedRules) {
        return QuoteResponse.builder()
                .quoteId(quote.getId())
                .productName(quote.getProduct().getName())
                .zoneName(quote.getZone().getName())
                .clientName(quote.getClientName())
                .clientAge(quote.getClientAge())
                .basePrice(quote.getBasePrice())
                .finalPrice(quote.getFinalPrice())
                .appliedRules(appliedRules)
                .createdAt(quote.getCreatedAt())
                .build();
    }

    /**
     * Get a quote by ID.
     * This method is provided as a reference for how to retrieve and return quotes.
     *
     * @param id the quote ID
     * @return the quote response
     * @throws IllegalArgumentException if quote not found
     */
    public QuoteResponse getQuote(Long id) {
        Quote quote = quoteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Quote not found with ID: " + id));

        List<String> appliedRules = deserializeRules(quote.getAppliedRules());
        return mapToResponse(quote, appliedRules);
    }

    /**
     * Deserialize the rules JSON string back to a list.
     *
     * @param rulesJson the JSON string
     * @return the list of rules
     */
    private List<String> deserializeRules(String rulesJson) {
        try {
            return objectMapper.readValue(rulesJson,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
        } catch (Exception e) {
            log.error("Error deserializing rules from JSON", e);
            return new ArrayList<>();
        }
    }

    /**
     * Get all quotes from the database.
     *
     * @return list of all quote responses
     */
    public List<QuoteResponse> getAllQuotes() {
        return quoteRepository.findAll().stream()
                .map(quote -> {
                    List<String> appliedRules = deserializeRules(quote.getAppliedRules());
                    return mapToResponse(quote, appliedRules);
                })
                .toList();
    }

    /**
     * Get quotes filtered by product ID.
     *
     * @param productId the product ID
     * @return list of quote responses for the specified product
     */
    public List<QuoteResponse> getQuotesByProductId(Long productId) {
        return quoteRepository.findByProductId(productId).stream()
                .map(quote -> {
                    List<String> appliedRules = deserializeRules(quote.getAppliedRules());
                    return mapToResponse(quote, appliedRules);
                })
                .toList();
    }

    /**
     * Get quotes with final price above a minimum threshold.
     *
     * @param minPrice the minimum price threshold
     * @return list of quote responses with finalPrice >= minPrice
     */
    public List<QuoteResponse> getQuotesAbovePrice(Double minPrice) {
        return quoteRepository.findByFinalPriceAbove(new java.math.BigDecimal(minPrice)).stream()
                .map(quote -> {
                    List<String> appliedRules = deserializeRules(quote.getAppliedRules());
                    return mapToResponse(quote, appliedRules);
                })
                .toList();
    }
}
