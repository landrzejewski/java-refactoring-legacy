package pl.training.exercises.m4.ex10_shipping_fees.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.exercises.m4.ex10_shipping_fees.CourierApi;
import pl.training.exercises.m4.ex10_shipping_fees.FeeCalculator;
import pl.training.exercises.m4.ex10_shipping_fees.FeeQuote;

/**
 * Rozwiązanie: cztery decyzje, cztery stałe. Dwie trójki to dwie decyzje (handlowa i techniczna), więc dwie
 * nazwy. Stawka VAT z literału tekstowego. {@code 1} w pętli i {@code 100} przy procentach zostają.
 */
public class ShippingFees implements FeeCalculator {
    private static final BigDecimal MAX_PARCEL_WEIGHT_KG = new BigDecimal("30");
    private static final int FREE_SHIPPING_MIN_ITEMS = 3;
    private static final int COURIER_API_MAX_ATTEMPTS = 3;
    private static final BigDecimal VAT_RATE = new BigDecimal("0.23");

    private final CourierApi courier;

    public ShippingFees(CourierApi courier) {
        this.courier = courier;
    }

    @Override
    public FeeQuote fee(int itemCount, BigDecimal weightKg) {
        if (weightKg.compareTo(MAX_PARCEL_WEIGHT_KG) > 0) {
            throw new IllegalArgumentException("paczka cięższa niż " + MAX_PARCEL_WEIGHT_KG + " kg: " + weightKg);
        }
        if (itemCount >= FREE_SHIPPING_MIN_ITEMS) {
            return new FeeQuote(new BigDecimal("0.00"), "darmowa dostawa");
        }
        BigDecimal net = null;
        for (int attempt = 1; attempt <= COURIER_API_MAX_ATTEMPTS; attempt++) {
            try {
                net = courier.netPriceFor(weightKg);
                break;
            } catch (RuntimeException e) {
                if (attempt == COURIER_API_MAX_ATTEMPTS) {
                    throw e;
                }
            }
        }
        BigDecimal gross = net.add(net.multiply(VAT_RATE)).setScale(2, RoundingMode.HALF_UP);
        String percent = VAT_RATE.multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString();
        return new FeeQuote(gross, "w tym " + percent + "% VAT");
    }
}
