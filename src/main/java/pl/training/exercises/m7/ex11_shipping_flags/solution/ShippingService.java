package pl.training.exercises.m7.ex11_shipping_flags.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.exercises.m7.ex11_shipping_flags.Order;
import pl.training.exercises.m7.ex11_shipping_flags.Shipment;

/**
 * Rozwiązanie: o szybkości decyduje wartość {@link ShippingSpeed}, wybrana raz przez wywołującego. Żadna metoda
 * prywatna nie dostaje już flagi ani nie sprawdza szybkości warunkiem. Stara metoda {@code ship(Order, boolean, boolean)}
 * została usunięta po przełączeniu obu klientów.
 *
 * <p>{@code insured} zostaje {@code boolean}: to dana z formularza (klient zaznaczył ubezpieczenie), która dolicza
 * opłatę, i nie wędruje przez kolejne metody.
 */
public class ShippingService {
    private static final BigDecimal INSURANCE_RATE = new BigDecimal("0.01");
    private static final BigDecimal MIN_INSURANCE = new BigDecimal("2.00");

    public ShippingService() {
    }

    public Shipment ship(Order order, ShippingSpeed speed, boolean insured) {
        BigDecimal price = insured ? speed.basePrice().add(insurance(order)) : speed.basePrice();
        return new Shipment(speed.carrier(order), price, speed.label(order));
    }

    private static BigDecimal insurance(Order order) {
        BigDecimal fee = order.value().multiply(INSURANCE_RATE).setScale(2, RoundingMode.HALF_UP);
        return fee.max(MIN_INSURANCE);
    }
}
