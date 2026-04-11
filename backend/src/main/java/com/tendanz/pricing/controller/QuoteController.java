package com.tendanz.pricing.controller;

import com.tendanz.pricing.dto.QuoteRequest;
import com.tendanz.pricing.dto.QuoteResponse;
import com.tendanz.pricing.service.PricingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/quotes")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
@Slf4j
public class QuoteController {

    private final PricingService pricingService;

     // Create a new quote 
    @PostMapping
    public ResponseEntity<QuoteResponse> createQuote(@Valid @RequestBody QuoteRequest request) {
        log.info("Creating quote for client: {}", request.getClientName());
        QuoteResponse response = pricingService.calculateQuote(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get a quote by ID
    @GetMapping("/{id}")
    public ResponseEntity<QuoteResponse> getQuote(@PathVariable Long id) {
        log.info("Fetching quote with ID: {}", id);
        QuoteResponse response = pricingService.getQuote(id);
        return ResponseEntity.ok(response);
    }

    // Get all quotes with optional filters
    @GetMapping

    public ResponseEntity<List<QuoteResponse>> getAllQuotes(
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Double minPrice) {
        log.info("Fetching quotes with filters - productId: {}, minPrice: {}", productId, minPrice);

        List<QuoteResponse> responses;

        if (productId != null && minPrice != null) {
            // Both filters: find quotes for product ID and above minPrice
            List<QuoteResponse> productQuotes = pricingService.getQuotesByProductId(productId);
            responses = productQuotes.stream()
                    .filter(q -> q.getFinalPrice().doubleValue() >= minPrice)
                    .toList();
        } else if (productId != null) {
            // Only productId filter
            responses = pricingService.getQuotesByProductId(productId);
        } else if (minPrice != null) {
            // Only minPrice filter
            responses = pricingService.getQuotesAbovePrice(minPrice);
        } else {
            // No filters: get all quotes
            responses = pricingService.getAllQuotes();
        }

        return ResponseEntity.ok(responses);
    }
}
