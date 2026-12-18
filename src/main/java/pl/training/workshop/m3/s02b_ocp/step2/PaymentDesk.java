package pl.training.workshop.m3.s02b_ocp.step2;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Map;

import pl.training.workshop.m3.s02b_ocp.Checkout;
import pl.training.workshop.m3.s02b_ocp.Receipt;

/**
 * Krok 2: także {@code supports} należy do obiektu metody płatności.
 * Nazwa metody zamienia się w obiekt w jednym miejscu - {@link #method(String)}. Został switch w {@code pay}.
 */
public final class PaymentDesk implements Checkout {
    private final Map<String, PaymentMethod> methods = Map.of(
            "card", new CardPayment(),
            "transfer", new BankTransfer());

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public PaymentDesk() {
    }

    @Override
    public BigDecimal fee(String method, BigDecimal amount) {
        return method(method).fee(amount);
    }

    @Override
    public boolean supports(String method, Currency currency) {
        return method(method).supports(currency);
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

    /** Jedyne miejsce, które zamienia nazwę na metodę płatności. Komunikat jak w start. */
    private PaymentMethod method(String name) {
        PaymentMethod method = methods.get(name);
        if (method == null) {
            throw new IllegalArgumentException("unknown payment method: " + name);
        }
        return method;
    }
}
