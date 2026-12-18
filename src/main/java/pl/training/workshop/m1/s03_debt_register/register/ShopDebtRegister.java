package pl.training.workshop.m1.s03_debt_register.register;

import java.util.List;
import java.util.OptionalInt;

/** Rejestr długu sklepu - pozycja z przykładu na slajdzie 1.3 dotyczy kodu start tej sceny. */
public final class ShopDebtRegister {

    public static final DebtItem LOYALTY_RULE_COPIES = new DebtItem(
            "trzy kopie reguły rabatu stałego klienta (CartSummary, CheckoutService, InvoiceIssuer); "
                    + "tymczasowe obejście pozostawione na stałe",
            "dwa błędy w ostatnich pięciu zmianach rabatów, około trzech osobodni (0,6 na zmianę)",
            4, 7, 0.6, OptionalInt.of(5),
            "zespół sprzedaży, przegląd na koniec kwartału");

    private ShopDebtRegister() {
    }

    public static List<DebtItem> entries() {
        return List.of(LOYALTY_RULE_COPIES);
    }
}
