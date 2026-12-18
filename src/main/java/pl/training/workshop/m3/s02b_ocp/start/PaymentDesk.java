package pl.training.workshop.m3.s02b_ocp.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;

import pl.training.workshop.m3.s02b_ocp.Checkout;
import pl.training.workshop.m3.s02b_ocp.Receipt;

/**
 * Start: wiedza o metodach płatności rozproszona w trzech instrukcjach switch. Nowa metoda to zmiana
 * każdej z nich; pominięcie jednej kompiluje się i wychodzi dopiero w czasie działania (slajd 3.2 OCP).
 */
public final class PaymentDesk implements Checkout {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public PaymentDesk() {
    }

    @Override
    public BigDecimal fee(String method, BigDecimal amount) {
        switch (method) {
            case "card":
                return amount.multiply(new BigDecimal("0.015")).setScale(2, RoundingMode.HALF_UP);
            case "transfer":
                return new BigDecimal("1.00");
            default:
                throw new IllegalArgumentException("unknown payment method: " + method);
        }
    }

    @Override
    public boolean supports(String method, Currency currency) {
        switch (method) {
            case "card":
                return currency.getCurrencyCode().equals("PLN") || currency.getCurrencyCode().equals("EUR")
                        || currency.getCurrencyCode().equals("USD");
            case "transfer":
                return currency.getCurrencyCode().equals("PLN");
            default:
                throw new IllegalArgumentException("unknown payment method: " + method);
        }
    }

    @Override
    public Receipt pay(String method, String orderId, BigDecimal amount, Currency currency) {
        switch (method) {
            case "card":
                if (!supports(method, currency)) {
                    throw new IllegalArgumentException(method + " does not support " + currency);
                }
                return new Receipt(orderId, "CARD-" + orderId, amount.add(fee(method, amount)));
            case "transfer":
                if (!supports(method, currency)) {
                    throw new IllegalArgumentException(method + " does not support " + currency);
                }
                return new Receipt(orderId, "TR/" + orderId, amount.add(fee(method, amount)));
            default:
                throw new IllegalArgumentException("unknown payment method: " + method);
        }
    }
}
