package org.hem.reimbursementmanagement.Utils;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class to map countries to their respective currencies
 */
public class CurrencyMapper {

    private static final Map<String, CurrencyInfo> COUNTRY_CURRENCY_MAP = new HashMap<>();

    static {
        // India
        COUNTRY_CURRENCY_MAP.put("IN", new CurrencyInfo("INR", "Indian Rupee", "₹"));
        COUNTRY_CURRENCY_MAP.put("India", new CurrencyInfo("INR", "Indian Rupee", "₹"));

        // United States
        COUNTRY_CURRENCY_MAP.put("US", new CurrencyInfo("USD", "US Dollar", "$"));
        COUNTRY_CURRENCY_MAP.put("USA", new CurrencyInfo("USD", "US Dollar", "$"));
        COUNTRY_CURRENCY_MAP.put("United States", new CurrencyInfo("USD", "US Dollar", "$"));

        // United Kingdom
        COUNTRY_CURRENCY_MAP.put("GB", new CurrencyInfo("GBP", "British Pound", "£"));
        COUNTRY_CURRENCY_MAP.put("UK", new CurrencyInfo("GBP", "British Pound", "£"));
        COUNTRY_CURRENCY_MAP.put("United Kingdom", new CurrencyInfo("GBP", "British Pound", "£"));

        // Canada
        COUNTRY_CURRENCY_MAP.put("CA", new CurrencyInfo("CAD", "Canadian Dollar", "$"));
        COUNTRY_CURRENCY_MAP.put("Canada", new CurrencyInfo("CAD", "Canadian Dollar", "$"));

        // Australia
        COUNTRY_CURRENCY_MAP.put("AU", new CurrencyInfo("AUD", "Australian Dollar", "$"));
        COUNTRY_CURRENCY_MAP.put("Australia", new CurrencyInfo("AUD", "Australian Dollar", "$"));

        // Germany
        COUNTRY_CURRENCY_MAP.put("DE", new CurrencyInfo("EUR", "Euro", "€"));
        COUNTRY_CURRENCY_MAP.put("Germany", new CurrencyInfo("EUR", "Euro", "€"));

        // France
        COUNTRY_CURRENCY_MAP.put("FR", new CurrencyInfo("EUR", "Euro", "€"));
        COUNTRY_CURRENCY_MAP.put("France", new CurrencyInfo("EUR", "Euro", "€"));

        // Japan
        COUNTRY_CURRENCY_MAP.put("JP", new CurrencyInfo("JPY", "Japanese Yen", "¥"));
        COUNTRY_CURRENCY_MAP.put("Japan", new CurrencyInfo("JPY", "Japanese Yen", "¥"));

        // Singapore
        COUNTRY_CURRENCY_MAP.put("SG", new CurrencyInfo("SGD", "Singapore Dollar", "$"));
        COUNTRY_CURRENCY_MAP.put("Singapore", new CurrencyInfo("SGD", "Singapore Dollar", "$"));

        // Hong Kong
        COUNTRY_CURRENCY_MAP.put("HK", new CurrencyInfo("HKD", "Hong Kong Dollar", "$"));
        COUNTRY_CURRENCY_MAP.put("Hong Kong", new CurrencyInfo("HKD", "Hong Kong Dollar", "$"));

        // Default to USD if country not found
    }

    public static CurrencyInfo getCurrency(String country) {
        if (country == null || country.isEmpty()) {
            return new CurrencyInfo("USD", "US Dollar", "$");
        }

        CurrencyInfo info = COUNTRY_CURRENCY_MAP.get(country);
        if (info == null) {
            info = COUNTRY_CURRENCY_MAP.get(country.toUpperCase());
        }
        if (info == null) {
            // Default to USD if country not found
            return new CurrencyInfo("USD", "US Dollar", "$");
        }

        return info;
    }

    /**
     * Inner class to hold currency information
     */
    public static class CurrencyInfo {
        private final String code;
        private final String name;
        private final String symbol;

        public CurrencyInfo(String code, String name, String symbol) {
            this.code = code;
            this.name = name;
            this.symbol = symbol;
        }

        public String getCode() { return code; }
        public String getName() { return name; }
        public String getSymbol() { return symbol; }
    }
}

