package pl.training.workshop.m1.s03_debt_register.step3;

import java.math.BigDecimal;

import pl.training.workshop.m1.s03_debt_register.CartSummaryView;

/** Baner w koszyku. Krok 2: korzysta z {@link LoyaltyDiscount} - pierwsza kopia reguły spłacona. */
public class CartSummary implements CartSummaryView {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CartSummary() {
    }

    @Override
    public String banner(BigDecimal goods, int paidOrders) {
        if (LoyaltyDiscount.qualifies(paidOrders)) {
            return "Jako stały klient oszczędzasz " + LoyaltyDiscount.amount(goods) + " zł";
        }
        return "Jeszcze " + LoyaltyDiscount.ordersMissing(paidOrders) + " zamówień do rabatu stałego klienta";
    }
}
