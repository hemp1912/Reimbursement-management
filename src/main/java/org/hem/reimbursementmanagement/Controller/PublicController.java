package org.hem.reimbursementmanagement.Controller;

import org.hem.reimbursementmanagement.Utils.CurrencyMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    /**
     * Get all supported countries with their currencies
     * Used by frontend country dropdown on signup page
     */
    @GetMapping("/countries")
    public ResponseEntity<?> getAllCountries() {
        List<Map<String, String>> countries = new ArrayList<>();

        // Add all supported countries
        countries.add(createCountryEntry("IN", "India", "INR", "₹"));
        countries.add(createCountryEntry("US", "United States", "USD", "$"));
        countries.add(createCountryEntry("GB", "United Kingdom", "GBP", "£"));
        countries.add(createCountryEntry("CA", "Canada", "CAD", "$"));
        countries.add(createCountryEntry("AU", "Australia", "AUD", "$"));
        countries.add(createCountryEntry("DE", "Germany", "EUR", "€"));
        countries.add(createCountryEntry("FR", "France", "EUR", "€"));
        countries.add(createCountryEntry("JP", "Japan", "JPY", "¥"));
        countries.add(createCountryEntry("SG", "Singapore", "SGD", "$"));
        countries.add(createCountryEntry("HK", "Hong Kong", "HKD", "$"));

        return ResponseEntity.ok(countries);
    }

    private Map<String, String> createCountryEntry(String code, String name, String currency, String symbol) {
        return Map.of(
            "code", code,
            "name", name,
            "currency", currency,
            "symbol", symbol
        );
    }
}

