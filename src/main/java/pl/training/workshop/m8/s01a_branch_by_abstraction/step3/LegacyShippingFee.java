package pl.training.workshop.m8.s01a_branch_by_abstraction.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Dotychczasowy cennik przeniesiony z {@code CheckoutService.quote} BEZ ZMIAN, razem z {@code double},
 * progiem {@code >= 200} i zaokrągleniem przez {@code Math.round}. Poprawki w trakcie przenoszenia
 * zmieniłyby zachowanie, a tego krok 1 nie może robić. Typy docelowe pojawiają się tylko na granicy.
 */
final class LegacyShippingFee implements ShippingFeeCalculator {
    @Override
    public BigDecimal feeFor(Shipment shipment) {
        double kg = shipment.weightGrams() / 1000.0;
        double fee;
        if (shipment.goodsValue().doubleValue() >= 200) {
            fee = 0;
        } else if (kg <= 1) {
            fee = 9.99;
        } else if (kg <= 5) {
            fee = 14.99;
        } else {
            fee = 14.99 + Math.ceil(kg - 5) * 2.5;
        }
        if (shipment.express()) {
            fee += 19.9;
        }
        fee = Math.round(fee * 100) / 100.0;
        return BigDecimal.valueOf(fee).setScale(2, RoundingMode.HALF_UP);
    }
}
