package pl.training.exercises.m7.ex11_shipping_flags.solution;

import java.math.BigDecimal;

import pl.training.exercises.m7.ex11_shipping_flags.Order;

/**
 * Szybkość dostawy: pojęcie z dziedziny, które może mieć więcej wartości (np. SAME_DAY), więc typ wyliczeniowy.
 * Każda wartość sama wie, jaki ma przewoźnik, cenę bazową i oznaczenie etykiety. Decyzję podejmuje się raz,
 * a dalej przekazuje obiekt wariantu zamiast flagi (slajd 7.11).
 */
public enum ShippingSpeed {
    STANDARD("12.99", "STD/") {
        @Override
        String carrier(Order order) {
            return "INPOST";
        }
    },
    EXPRESS("24.90", "EXP/") {
        @Override
        String carrier(Order order) {
            return order.value().compareTo(new BigDecimal("1000")) > 0 ? "DHL-EXPRESS" : "DPD-EXPRESS";
        }
    };

    private final BigDecimal basePrice;
    private final String labelPrefix;

    ShippingSpeed(String basePrice, String labelPrefix) {
        this.basePrice = new BigDecimal(basePrice);
        this.labelPrefix = labelPrefix;
    }

    /** Tłumaczenie danej z formularza na typ - w jednym miejscu, na granicy systemu. */
    public static ShippingSpeed fromCheckoutForm(boolean expressChecked) {
        return expressChecked ? EXPRESS : STANDARD;
    }

    abstract String carrier(Order order);

    BigDecimal basePrice() {
        return basePrice;
    }

    String label(Order order) {
        return labelPrefix + order.id();
    }
}
