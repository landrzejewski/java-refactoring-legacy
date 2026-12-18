package pl.training.workshop.m3.s01a_dry.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Moduł faktur. Druga kopia reguły (5% i odjęcie) zastąpiona odwołaniem do {@link LoyaltyDiscount}. */
class InvoiceIssuer {
    private final LoyaltyDiscount loyalty;

    InvoiceIssuer(LoyaltyDiscount loyalty) {
        this.loyalty = loyalty;
    }

    String issue(Customer customer, BigDecimal total) {
        BigDecimal amount = loyalty.apply(customer, total);
        return "Faktura dla: " + customer.name() + (loyalty.isRegular(customer) ? " (stały klient)" : "") + "\n"
                + "Wartość: " + total.setScale(2, RoundingMode.HALF_UP) + "\n"
                + "Rabat: " + total.subtract(amount).setScale(2, RoundingMode.HALF_UP) + "\n"
                + "Do zapłaty: " + amount;
    }
}
