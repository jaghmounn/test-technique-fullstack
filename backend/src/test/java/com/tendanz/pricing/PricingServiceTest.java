package com.tendanz.pricing;

import com.tendanz.pricing.dto.QuoteRequest;
import com.tendanz.pricing.dto.QuoteResponse;
import com.tendanz.pricing.entity.PricingRule;
import com.tendanz.pricing.entity.Product;
import com.tendanz.pricing.entity.Quote;
import com.tendanz.pricing.entity.Zone;
import com.tendanz.pricing.repository.PricingRuleRepository;
import com.tendanz.pricing.repository.ProductRepository;
import com.tendanz.pricing.repository.QuoteRepository;
import com.tendanz.pricing.repository.ZoneRepository;
import com.tendanz.pricing.service.PricingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for PricingService.
 *
 * TODO: Implement at least 5 test cases covering:
 * - Quote calculation for different age categories (YOUNG, ADULT, SENIOR,
 * ELDERLY)
 * - Different zone risk coefficients
 * - Edge cases (minimum age 18, maximum age 99, boundary between categories)
 * - Error handling (invalid product ID, invalid zone code)
 * - Quote retrieval by ID
 *
 * The @BeforeEach setUp() method below creates test data you can use.
 * Add your test methods below the existing structure.
 */
@DataJpaTest
@Import({ PricingService.class, ObjectMapper.class })
class PricingServiceTest {

        @Autowired
        private PricingService pricingService;

        @Autowired
        private ProductRepository productRepository;

        @Autowired
        private ZoneRepository zoneRepository;

        @Autowired
        private PricingRuleRepository pricingRuleRepository;

        @Autowired
        private QuoteRepository quoteRepository;

        private Product product;
        private Zone zone;
        private PricingRule pricingRule;

        @BeforeEach
        void setUp() {
                // Load existing test data from data.sql instead of creating duplicates
                // Auto Insurance (ID 1) with zone Tunis (TUN) and 1.20 coefficient
                product = productRepository.findById(1L)
                                .orElseThrow(() -> new RuntimeException("Product not found - check data.sql"));

                zone = zoneRepository.findByCode("TUN")
                                .orElseThrow(() -> new RuntimeException("Zone TUN not found - check data.sql"));

                pricingRule = pricingRuleRepository.findByProductId(1L)
                                .orElseThrow(() -> new RuntimeException(
                                                "Pricing rule for product 1 not found - check data.sql"));
        }

        /**
         * TODO: Test quote calculation for an adult client (age 25-45).
         *
         * Expected: 500.00 × 1.00 (adult) × 1.20 (Tunis) = 600.00 TND
         */
        @Test
        void testCalculateQuoteForAdult() {
                QuoteRequest request = QuoteRequest.builder()
                                .productId(product.getId())
                                .zoneCode(zone.getCode())
                                .clientName("John Doe")
                                .clientAge(30)
                                .build();

                QuoteResponse response = pricingService.calculateQuote(request);

                assertEquals(0, new BigDecimal("600.00").compareTo(response.getFinalPrice()));
                assertEquals(0, new BigDecimal("500.00").compareTo(response.getBasePrice()));
                assertEquals("John Doe", response.getClientName());
                assertEquals(30, response.getClientAge());
                assertNotNull(response.getQuoteId());
                assertNotNull(response.getAppliedRules());
                assertFalse(response.getAppliedRules().isEmpty());
        }

        /**
         * TODO: Test quote calculation for a young client (age 18-24).
         *
         * Expected: 500.00 × 1.30 (young) × 1.20 (Tunis) = 780.00 TND
         */
        @Test
        void testCalculateQuoteForYoungClient() {
                QuoteRequest request = QuoteRequest.builder()
                                .productId(product.getId())
                                .zoneCode(zone.getCode())
                                .clientName("Jane Smith")
                                .clientAge(22)
                                .build();

                QuoteResponse response = pricingService.calculateQuote(request);

                assertEquals(0, new BigDecimal("780.00").compareTo(response.getFinalPrice()));
                assertEquals(0, new BigDecimal("500.00").compareTo(response.getBasePrice()));
                assertEquals("Jane Smith", response.getClientName());
                assertEquals(22, response.getClientAge());
                assertNotNull(response.getQuoteId());
        }

        /**
         * TODO: Test quote calculation for a senior client (age 46-65).
         *
         * Expected: 500.00 × 1.20 (senior) × 1.20 (Tunis) = 720.00 TND
         */
        @Test
        void testCalculateQuoteForSeniorClient() {
                QuoteRequest request = QuoteRequest.builder()
                                .productId(product.getId())
                                .zoneCode(zone.getCode())
                                .clientName("Robert Johnson")
                                .clientAge(55)
                                .build();

                QuoteResponse response = pricingService.calculateQuote(request);

                assertEquals(0, new BigDecimal("720.00").compareTo(response.getFinalPrice()));
                assertEquals(0, new BigDecimal("500.00").compareTo(response.getBasePrice()));
                assertEquals("Robert Johnson", response.getClientName());
                assertEquals(55, response.getClientAge());
                assertNotNull(response.getQuoteId());
        }

        /**
         * Test quote calculation for an elderly client (age 66-99).
         * Expected: 500.00 × 1.50 (elderly) × 1.20 (Tunis) = 900.00 TND
         */
        @Test
        void testCalculateQuoteForElderlyClient() {
                QuoteRequest request = QuoteRequest.builder()
                                .productId(product.getId())
                                .zoneCode(zone.getCode())
                                .clientName("Maria Garcia")
                                .clientAge(75)
                                .build();

                QuoteResponse response = pricingService.calculateQuote(request);

                assertEquals(0, new BigDecimal("900.00").compareTo(response.getFinalPrice()));
                assertEquals(0, new BigDecimal("500.00").compareTo(response.getBasePrice()));
                assertEquals("Maria Garcia", response.getClientName());
                assertEquals(75, response.getClientAge());
                assertNotNull(response.getQuoteId());
        }

        /**
         * TODO: Test that requesting a quote with an invalid product ID
         * throws IllegalArgumentException.
         */
        @Test
        void testCalculateQuoteWithInvalidProductId() {
                QuoteRequest request = QuoteRequest.builder()
                                .productId(999L) // Non-existent product ID
                                .zoneCode(zone.getCode())
                                .clientName("John Doe")
                                .clientAge(30)
                                .build();

                assertThrows(IllegalArgumentException.class, () -> pricingService.calculateQuote(request));
        }

        /**
         * TODO: Test that requesting a quote with an invalid zone code
         * throws IllegalArgumentException.
         */
        @Test
        void testCalculateQuoteWithInvalidZoneCode() {
                QuoteRequest request = QuoteRequest.builder()
                                .productId(product.getId())
                                .zoneCode("INVALID") // Non-existent zone code
                                .clientName("John Doe")
                                .clientAge(30)
                                .build();

                assertThrows(IllegalArgumentException.class, () -> pricingService.calculateQuote(request));
        }

        /**
         * Test quote retrieval by ID.
         * Create a quote, then retrieve it with pricingService.getQuote(id).
         * Verify all fields match.
         */
        @Test
        void testGetQuoteById() {
                // Create a quote first
                QuoteRequest request = QuoteRequest.builder()
                                .productId(product.getId())
                                .zoneCode(zone.getCode())
                                .clientName("Test Client")
                                .clientAge(35)
                                .build();

                QuoteResponse createdResponse = pricingService.calculateQuote(request);
                Long quoteId = createdResponse.getQuoteId();

                // Retrieve the quote by ID
                QuoteResponse retrievedResponse = pricingService.getQuote(quoteId);

                assertEquals(createdResponse.getQuoteId(), retrievedResponse.getQuoteId());
                assertEquals(createdResponse.getClientName(), retrievedResponse.getClientName());
                assertEquals(createdResponse.getClientAge(), retrievedResponse.getClientAge());
                assertEquals(createdResponse.getFinalPrice(), retrievedResponse.getFinalPrice());
                assertEquals(createdResponse.getBasePrice(), retrievedResponse.getBasePrice());
        }

        /**
         * Test edge cases: age boundaries.
         * - Age 24 should be YOUNG, age 25 should be ADULT
         * - Age 45 should be ADULT, age 46 should be SENIOR
         * - Age 65 should be SENIOR, age 66 should be ELDERLY
         */
        @Test
        void testAgeBoundariesYoungToAdult() {
                // Age 24 -> YOUNG (1.30 factor)
                QuoteRequest request24 = QuoteRequest.builder()
                                .productId(product.getId())
                                .zoneCode(zone.getCode())
                                .clientName("Young Client")
                                .clientAge(24)
                                .build();
                QuoteResponse response24 = pricingService.calculateQuote(request24);
                assertEquals(0, new BigDecimal("780.00").compareTo(response24.getFinalPrice())); // 500 × 1.30 × 1.20

                // Age 25 -> ADULT (1.00 factor)
                QuoteRequest request25 = QuoteRequest.builder()
                                .productId(product.getId())
                                .zoneCode(zone.getCode())
                                .clientName("Adult Client")
                                .clientAge(25)
                                .build();
                QuoteResponse response25 = pricingService.calculateQuote(request25);
                assertEquals(0, new BigDecimal("600.00").compareTo(response25.getFinalPrice())); // 500 × 1.00 × 1.20
        }

        @Test
        void testAgeBoundariesAdultToSenior() {
                // Age 45 -> ADULT (1.00 factor)
                QuoteRequest request45 = QuoteRequest.builder()
                                .productId(product.getId())
                                .zoneCode(zone.getCode())
                                .clientName("Adult Client")
                                .clientAge(45)
                                .build();
                QuoteResponse response45 = pricingService.calculateQuote(request45);
                assertEquals(0, new BigDecimal("600.00").compareTo(response45.getFinalPrice())); // 500 × 1.00 × 1.20

                // Age 46 -> SENIOR (1.20 factor)
                QuoteRequest request46 = QuoteRequest.builder()
                                .productId(product.getId())
                                .zoneCode(zone.getCode())
                                .clientName("Senior Client")
                                .clientAge(46)
                                .build();
                QuoteResponse response46 = pricingService.calculateQuote(request46);
                assertEquals(0, new BigDecimal("720.00").compareTo(response46.getFinalPrice())); // 500 × 1.20 × 1.20
        }

        @Test
        void testAgeBoundariesSeniorToElderly() {
                // Age 65 -> SENIOR (1.20 factor)
                QuoteRequest request65 = QuoteRequest.builder()
                                .productId(product.getId())
                                .zoneCode(zone.getCode())
                                .clientName("Senior Client")
                                .clientAge(65)
                                .build();
                QuoteResponse response65 = pricingService.calculateQuote(request65);
                assertEquals(0, new BigDecimal("720.00").compareTo(response65.getFinalPrice())); // 500 × 1.20 × 1.20

                // Age 66 -> ELDERLY (1.50 factor)
                QuoteRequest request66 = QuoteRequest.builder()
                                .productId(product.getId())
                                .zoneCode(zone.getCode())
                                .clientName("Elderly Client")
                                .clientAge(66)
                                .build();
                QuoteResponse response66 = pricingService.calculateQuote(request66);
                assertEquals(0, new BigDecimal("900.00").compareTo(response66.getFinalPrice())); // 500 × 1.50 × 1.20
        }

        /**
         * Test getAllQuotes() returns non-empty list after creating quotes.
         */
        @Test
        void testGetAllQuotes() {
                // Create one quote
                QuoteRequest request = QuoteRequest.builder()
                                .productId(product.getId())
                                .zoneCode(zone.getCode())
                                .clientName("All Quotes Test")
                                .clientAge(30)
                                .build();
                pricingService.calculateQuote(request);

                List<QuoteResponse> allQuotes = pricingService.getAllQuotes();

                assertFalse(allQuotes.isEmpty());
                assertEquals(1, allQuotes.size()); // at least the one we created
                assertEquals("All Quotes Test", allQuotes.get(0).getClientName());
        }

        /**
         * Test getQuotesByProductId() for valid product.
         */
        @Test
        void testGetQuotesByProductId_valid() {
                // Create quote for product 1
                QuoteRequest request = QuoteRequest.builder()
                                .productId(product.getId())
                                .zoneCode(zone.getCode())
                                .clientName("Product Filter Test")
                                .clientAge(30)
                                .build();
                pricingService.calculateQuote(request);

                List<QuoteResponse> productQuotes = pricingService.getQuotesByProductId(product.getId());

                assertFalse(productQuotes.isEmpty());
                assertEquals("Product Filter Test", productQuotes.get(0).getClientName());
        }

        @Test
        void testGetQuotesByProductId_invalid() {
                List<QuoteResponse> productQuotes = pricingService.getQuotesByProductId(999L);

                assertTrue(productQuotes.isEmpty());
        }

        /**
         * Test getQuotesAbovePrice() filters correctly.
         */
        @Test
        void testGetQuotesAbovePrice_hasMatches() {
                // Create low price (adult 600)
                QuoteRequest lowRequest = QuoteRequest.builder()
                                .productId(product.getId())
                                .zoneCode(zone.getCode())
                                .clientName("Low Price")
                                .clientAge(30)
                                .build();
                pricingService.calculateQuote(lowRequest);

                // Create high price (elderly 900)
                QuoteRequest highRequest = QuoteRequest.builder()
                                .productId(product.getId())
                                .zoneCode(zone.getCode())
                                .clientName("High Price")
                                .clientAge(75)
                                .build();
                pricingService.calculateQuote(highRequest);

                // Min 700 should return only high
                List<QuoteResponse> above700 = pricingService.getQuotesAbovePrice(700.0);

                assertEquals(1, above700.size());
                assertEquals("High Price", above700.get(0).getClientName());
                assertEquals(0, new BigDecimal("900.00").compareTo(above700.get(0).getFinalPrice()));
        }

        @Test
        void testGetQuotesAbovePrice_noMatches() {
                // Create low prices
                QuoteRequest request = QuoteRequest.builder()
                                .productId(product.getId())
                                .zoneCode(zone.getCode())
                                .clientName("Low")
                                .clientAge(30)
                                .build();
                pricingService.calculateQuote(request);

                List<QuoteResponse> above1000 = pricingService.getQuotesAbovePrice(1000.0);

                assertTrue(above1000.isEmpty());
        }
}
