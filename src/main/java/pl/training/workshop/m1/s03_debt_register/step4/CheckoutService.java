package pl.training.workshop.m1.s03_debt_register.step4;

import java.math.BigDecimal;

import pl.training.workshop.m1.s03_debt_register.CheckoutCalculation;

/** Kasa: kwota do zapłaty po rabacie stałego klienta. Krok 3: korzysta z {@link LoyaltyDiscount}. */
public class CheckoutService implements CheckoutCalculation {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CheckoutService() {
    }

    @Override
    public BigDecimal amountToPay(BigDecimal goods, int paidOrders) {
        BigDecimal amount = goods;
        if (LoyaltyDiscount.qualifies(paidOrders)) {
            amount = amount.subtract(LoyaltyDiscount.amount(goods));
        }
        return amount;
    }
}
