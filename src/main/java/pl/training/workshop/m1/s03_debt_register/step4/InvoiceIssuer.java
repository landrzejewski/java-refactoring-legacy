package pl.training.workshop.m1.s03_debt_register.step4;

import java.math.BigDecimal;

import pl.training.workshop.m1.s03_debt_register.InvoiceLines;

/** Faktura: linia rabatu. Krok 4: korzysta z {@link LoyaltyDiscount} - reguła ma już jedno miejsce. */
public class InvoiceIssuer implements InvoiceLines {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public InvoiceIssuer() {
    }

    @Override
    public String discountLine(BigDecimal goods, int paidOrders) {
        if (LoyaltyDiscount.qualifies(paidOrders)) {
            return "Rabat lojalnościowy 5%: -" + LoyaltyDiscount.amount(goods) + " zł";
        }
        return "";
    }
}
