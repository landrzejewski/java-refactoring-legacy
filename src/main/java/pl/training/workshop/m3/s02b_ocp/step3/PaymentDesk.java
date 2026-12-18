package pl.training.workshop.m3.s02b_ocp.step3;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Map;

import pl.training.workshop.m3.s02b_ocp.Checkout;
import pl.training.workshop.m3.s02b_ocp.Receipt;

/**
 * Krok 3: wszystkie operacje należą do obiektu metody płatności - nie ma już żadnego switch.
 * Nazwa metody zamienia się w obiekt w jednym miejscu - {@link #method(String)}. Sprawdzenie waluty przed
 * płatnością jest wspólne dla wszystkich metod, więc zostaje w kasie.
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
        PaymentMethod paymentMethod = method(method);
        if (!paymentMethod.supports(currency)) {
            throw new IllegalArgumentException(method + " does not support " + currency);
        }
        return paymentMethod.pay(orderId, amount);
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
