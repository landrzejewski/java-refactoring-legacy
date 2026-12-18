package pl.training.workshop.m1.s03_debt_register.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m1.s03_debt_register.CheckoutCalculation;

/** Kasa: kwota do zapłaty po rabacie stałego klienta. */
public class CheckoutService implements CheckoutCalculation {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CheckoutService() {
    }

    // KOPIA reguły stałego klienta. Pozostałe: InvoiceIssuer; wzorzec docelowy: LoyaltyDiscount.
    // Ograniczenie długu: zgodność kopii pilnuje LoyaltyCopiesContractTest.allCopiesAgree.
    @Override
    public BigDecimal amountToPay(BigDecimal goods, int paidOrders) {
        BigDecimal amount = goods;
        if (paidOrders > 9) {
            amount = amount.subtract(goods.multiply(new BigDecimal("5")).movePointLeft(2)
                    .setScale(2, RoundingMode.HALF_UP));
        }
        return amount;
    }
}
