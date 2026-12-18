package pl.training.workshop.m5.s00b_dispatch_overloading.step3;

import java.math.BigDecimal;

import pl.training.workshop.m5.s00b_dispatch_overloading.PaymentInfo;

/**
 * Płatność. Obiekt tej klasy (bez podklasy) to płatność przy odbiorze, czyli pobranie.
 *
 * <p>Krok 2: opłata to metoda NADPISYWANA {@link #fee()} zamiast przeciążeń {@code fee(Payment)},
 * {@code fee(CardPayment)}, {@code fee(BlikPayment)}. Implementację wybiera maszyna wirtualna według klasy obiektu,
 * więc typ zmiennej przestaje mieć znaczenie.
 */
public class Payment implements PaymentInfo {
    private static final BigDecimal CASH_ON_DELIVERY_FEE = new BigDecimal("5.00");

    private final String id;
    private final BigDecimal amount;

    public Payment(String id, BigDecimal amount) {
        this.id = id;
        this.amount = amount;
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public BigDecimal amount() {
        return amount;
    }

    @Override
    public String feeDescription() {
        return "opłata za pobranie";
    }

    public BigDecimal fee() {
        return CASH_ON_DELIVERY_FEE;
    }
}
