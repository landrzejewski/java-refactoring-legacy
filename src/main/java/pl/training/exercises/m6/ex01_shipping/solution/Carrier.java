package pl.training.exercises.m6.ex01_shipping.solution;

import java.math.BigDecimal;
import java.util.Map;

/** Klasa zamiast kodu typu: cała wiedza o przewoźniku w jednym miejscu. Kolejność stałych to kolejność ofert przy równej cenie. */
enum Carrier {

    AUTOMAT("AUTOMAT", "Automat paczkowy", "AU", 25_000, 2, "3.50",
            WeightBrackets.of(Map.of(8_000, "12.99", 16_000, "13.99"), "15.49")),
    KURIER("KURIER", "Kurier standard", "KS", 31_500, 2, "5.00",
            new PerStartedKilogram(new BigDecimal("14.00"), new BigDecimal("1.20"))),
    EKSPRES("EKSPRES", "Kurier ekspres", "KE", 40_000, 1, "6.00",
            new PerStartedKilogram(new BigDecimal("24.00"), new BigDecimal("0.90"))),
    POCZTA("POCZTA", "Poczta", "PP", 20_000, 3, "4.00",
            WeightBrackets.of(Map.of(1_000, "10.50", 2_000, "13.50", 5_000, "17.00"), "24.00"));

    private final String code;
    private final String displayName;
    private final String trackingPrefix;
    private final int maxWeightGrams;
    private final int deliveryDays;
    private final BigDecimal cashOnDeliveryFee;
    private final Tariff tariff;

    Carrier(String code, String displayName, String trackingPrefix, int maxWeightGrams, int deliveryDays,
            String cashOnDeliveryFee, Tariff tariff) {
        this.code = code;
        this.displayName = displayName;
        this.trackingPrefix = trackingPrefix;
        this.maxWeightGrams = maxWeightGrams;
        this.deliveryDays = deliveryDays;
        this.cashOnDeliveryFee = new BigDecimal(cashOnDeliveryFee);
        this.tariff = tariff;
    }

    static Carrier fromCode(String code) {
        for (Carrier carrier : values()) {
            if (carrier.code.equals(code)) {
                return carrier;
            }
        }
        throw new IllegalArgumentException("Nieznany przewoznik: " + code);
    }

    String code() {
        return code;
    }

    String displayName() {
        return displayName;
    }

    String trackingPrefix() {
        return trackingPrefix;
    }

    int maxWeightGrams() {
        return maxWeightGrams;
    }

    int deliveryDays() {
        return deliveryDays;
    }

    boolean accepts(int grams) {
        return grams > 0 && grams <= maxWeightGrams;
    }

    BigDecimal price(int grams, boolean cashOnDelivery) {
        BigDecimal price = tariff.priceFor(grams);
        return cashOnDelivery ? price.add(cashOnDeliveryFee) : price;
    }
}
