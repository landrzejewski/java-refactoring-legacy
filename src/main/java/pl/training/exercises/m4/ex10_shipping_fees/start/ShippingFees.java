package pl.training.exercises.m4.ex10_shipping_fees.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.exercises.m4.ex10_shipping_fees.CourierApi;
import pl.training.exercises.m4.ex10_shipping_fees.FeeCalculator;
import pl.training.exercises.m4.ex10_shipping_fees.FeeQuote;

/** Opłata za dostawę. Tu pracujesz. Nie zmieniaj konstruktora - używają go testy. */
public class ShippingFees implements FeeCalculator {
    private final CourierApi courier;

    public ShippingFees(CourierApi courier) {
        this.courier = courier;
    }

    @Override
    public FeeQuote fee(int itemCount, BigDecimal weightKg) {
        if (weightKg.compareTo(new BigDecimal("30")) > 0) {
            throw new IllegalArgumentException("paczka cięższa niż 30 kg: " + weightKg);
        }
        if (itemCount >= 3) {
            return new FeeQuote(new BigDecimal("0.00"), "darmowa dostawa");
        }
        BigDecimal net = null;
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                net = courier.netPriceFor(weightKg);
                break;
            } catch (RuntimeException e) {
                if (attempt == 3) {
                    throw e;
                }
            }
        }
        BigDecimal gross = net.add(net.multiply(BigDecimal.valueOf(0.23))).setScale(2, RoundingMode.HALF_UP);
        String percent = BigDecimal.valueOf(0.23).multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString();
        return new FeeQuote(gross, "w tym " + percent + "% VAT");
    }
}
