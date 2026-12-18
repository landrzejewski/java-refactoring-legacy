package pl.training.exercises.m7.ex11_shipping_flags.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.exercises.m7.ex11_shipping_flags.Order;
import pl.training.exercises.m7.ex11_shipping_flags.Shipment;

/**
 * Wysyłka zamówień. Tu pracujesz. Nie zmieniaj tylko konstruktora - używają go testy.
 *
 * <p>Flaga {@code express} wędruje przez trzy prywatne metody, a każda z nich ma własny {@code if (express)}.
 * Dział logistyki chce dodać dostawę tego samego dnia - dziś oznacza to drugą flagę w czterech sygnaturach.
 */
public class ShippingService {
    private static final BigDecimal INSURANCE_RATE = new BigDecimal("0.01");
    private static final BigDecimal MIN_INSURANCE = new BigDecimal("2.00");

    public ShippingService() {
    }

    public Shipment ship(Order order, boolean express, boolean insured) {
        String carrier = chooseCarrier(order, express);
        BigDecimal price = price(order, express, insured);
        String label = label(order, express);
        return new Shipment(carrier, price, label);
    }

    private String chooseCarrier(Order order, boolean express) {
        if (express) {
            return order.value().compareTo(new BigDecimal("1000")) > 0 ? "DHL-EXPRESS" : "DPD-EXPRESS";
        }
        return "INPOST";
    }

    private BigDecimal price(Order order, boolean express, boolean insured) {
        BigDecimal price = express ? new BigDecimal("24.90") : new BigDecimal("12.99");
        if (insured) {
            price = price.add(insurance(order));
        }
        return price;
    }

    private String label(Order order, boolean express) {
        return (express ? "EXP/" : "STD/") + order.id();
    }

    private static BigDecimal insurance(Order order) {
        BigDecimal fee = order.value().multiply(INSURANCE_RATE).setScale(2, RoundingMode.HALF_UP);
        return fee.max(MIN_INSURANCE);
    }
}
