package pl.training.workshop.m1.s03_debt_register.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m1.s03_debt_register.InvoiceLines;

/** Faktura: linia rabatu. Księgowość dopisała ją po audycie, licząc rabat po swojemu. */
public class InvoiceIssuer implements InvoiceLines {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public InvoiceIssuer() {
    }

    // KOPIA reguły stałego klienta. Pozostałe: CheckoutService; wzorzec docelowy: LoyaltyDiscount.
    // Ograniczenie długu: zgodność kopii pilnuje LoyaltyCopiesContractTest.allCopiesAgree.
    @Override
    public String discountLine(BigDecimal goods, int paidOrders) {
        if (!(paidOrders < 10)) {
            return "Rabat lojalnościowy 5%: -" + percent(goods, 5) + " zł";
        }
        return "";
    }

    private BigDecimal percent(BigDecimal amount, int percent) {
        return amount.multiply(BigDecimal.valueOf(percent)).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
