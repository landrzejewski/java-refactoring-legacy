package pl.training.workshop.m3.s01a_dry.step1;

import static java.math.BigDecimal.ZERO;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Moduł faktur. Ta sama reguła stałego klienta, postać druga: {@code isRegular()} i odjęcie 5%.
 * Narzędzie do wykrywania duplikatów nie zobaczy tu kopii - tekst i drzewo składniowe są inne (klon typu 4).
 */
class InvoiceIssuer {
    private static final BigDecimal FIVE_PERCENT = new BigDecimal("0.05");

    String issue(Customer customer, BigDecimal total) {
        BigDecimal discount = customer.isRegular() ? total.multiply(FIVE_PERCENT) : ZERO;
        BigDecimal amount = total.subtract(discount).setScale(2, RoundingMode.HALF_UP);
        return "Faktura dla: " + customer.name() + (customer.isRegular() ? " (stały klient)" : "") + "\n"
                + "Wartość: " + total.setScale(2, RoundingMode.HALF_UP) + "\n"
                + "Rabat: " + total.subtract(amount).setScale(2, RoundingMode.HALF_UP) + "\n"
                + "Do zapłaty: " + amount;
    }
}
