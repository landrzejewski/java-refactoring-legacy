package pl.training.exercises.m8.ex06_price_json.solution;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Oba formaty ceny. Czytelnik rozgałęzia się po numerze wersji: brak {@code "v"} to format 1. Kwoty tylko
 * w {@link BigDecimal} - {@code (long) (19.99 * 100)} to 1998.
 */
final class PriceJson {
    private static final Pattern VERSION = Pattern.compile("\"v\":\\s*(\\d+)");
    private static final Pattern V1_PRICE = Pattern.compile("\"price\":\\s*([0-9.]+)");
    private static final Pattern V2_AMOUNT = Pattern.compile("\"amountMinor\":\\s*(\\d+)");

    private PriceJson() {
    }

    static String v1(BigDecimal price) {
        return "{\"price\": " + price.toPlainString() + "}";
    }

    static String v2(BigDecimal price) {
        long minor = price.setScale(2).movePointRight(2).longValueExact();
        return "{\"v\":2,\"amountMinor\":" + minor + ",\"currency\":\"PLN\"}";
    }

    static BigDecimal read(String json) {
        Matcher version = VERSION.matcher(json);
        int v = version.find() ? Integer.parseInt(version.group(1)) : 1;
        return switch (v) {
            case 1 -> new BigDecimal(find(V1_PRICE, json));
            case 2 -> new BigDecimal(find(V2_AMOUNT, json)).movePointLeft(2);
            default -> throw new IllegalStateException("unknown price format v" + v);
        };
    }

    private static String find(Pattern pattern, String json) {
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            throw new IllegalStateException("bad price json " + json);
        }
        return matcher.group(1);
    }
}
