package pl.training.exercises.m6.ex06_shipping_quote_decorator.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Wycena przesyłki z usługami dodatkowymi zapisanymi flagami. Tu pracujesz.
 *
 * <p>Kolejność naliczania: kurier, ubezpieczenie (1% wartości paczki), pobranie (2% sumy naliczonej
 * do tej chwili), dostawa w sobotę (+12.00).
 */
public class ShippingQuote {
    private static final BigDecimal COURIER_FEE = new BigDecimal("14.99");
    private static final BigDecimal INSURANCE_RATE = new BigDecimal("0.01");
    private static final BigDecimal COD_RATE = new BigDecimal("0.02");
    private static final BigDecimal SATURDAY_FEE = new BigDecimal("12.00");

    private final BigDecimal parcelValue;
    private final boolean insurance;
    private final boolean cashOnDelivery;
    private final boolean saturdayDelivery;

    public ShippingQuote(BigDecimal parcelValue, boolean insurance, boolean cashOnDelivery, boolean saturdayDelivery) {
        this.parcelValue = parcelValue;
        this.insurance = insurance;
        this.cashOnDelivery = cashOnDelivery;
        this.saturdayDelivery = saturdayDelivery;
    }

    public boolean isCashOnDelivery() {
        return cashOnDelivery;
    }

    public BigDecimal price() {
        BigDecimal price = COURIER_FEE;
        if (insurance) {
            price = price.add(parcelValue.multiply(INSURANCE_RATE).setScale(2, RoundingMode.HALF_UP));
        }
        if (cashOnDelivery) {
            price = price.add(price.multiply(COD_RATE).setScale(2, RoundingMode.HALF_UP));
        }
        if (saturdayDelivery) {
            price = price.add(SATURDAY_FEE);
        }
        return price;
    }

    public String summary() {
        return "Kurier"
                + (insurance ? " + ubezpieczenie" : "")
                + (cashOnDelivery ? " + pobranie" : "")
                + (saturdayDelivery ? " + sobota" : "");
    }
}
