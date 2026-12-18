package pl.training.exercises.m4.ex07_loyalty_points;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Konto punktów, wspólne dla start (Twój kod) i solution. Generyczny po klasie konta, bo jej API zmienia się
 * w trakcie ćwiczenia. Hooki używają tylko konstruktora konta i trzech serwisów.
 *
 * @param <A> klasa {@code LoyaltyAccount} wariantu
 */
abstract class LoyaltyPointsContractTest<A> {

    protected abstract A newAccount(String customerId, int points);

    protected abstract int orderPaid(A account, BigDecimal total);

    protected abstract int itemReturned(A account, BigDecimal refund);

    protected abstract int redeemReward(A account, int cost);

    @Test
    @DisplayName("zakup za 129.99 zł: +12 punktów")
    void purchaseEarnsPoints() {
        assertEquals(12, orderPaid(newAccount("K-1", 0), new BigDecimal("129.99")));
    }

    @Test
    @DisplayName("nagroda za 10 punktów przy 12 na koncie: zostają 2")
    void rewardSpendsPoints() {
        A account = newAccount("K-1", 12);
        assertEquals(2, redeemReward(account, 10));
    }

    @Test
    @DisplayName("za mało punktów na nagrodę: wyjątek z dokładnym komunikatem, saldo bez zmian")
    void rewardNeedsEnoughPoints() {
        A account = newAccount("K-1", 7);
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> redeemReward(account, 10));
        assertEquals("za mało punktów na koncie K-1", error.getMessage());
        assertEquals("{\"customerId\":\"K-1\",\"points\":7}", PropertyExport.toJson(account));
    }

    /**
     * Test charakteryzujący: zwrot po wydaniu punktów schodzi poniżej zera. Łapie użycie {@code spend} (ze
     * sprawdzeniem salda) do korekty po zwrocie i walidację dodaną „przy okazji”.
     */
    @Test
    @DisplayName("zwrot po wymianie punktów: saldo może zejść poniżej zera")
    void returnAfterRewardGoesNegative() {
        A account = newAccount("K-1", 12);
        redeemReward(account, 10);
        assertEquals(-3, itemReturned(account, new BigDecimal("50.00")));
    }

    /** Łapie getter bez przedrostka {@code get} (klucz znika) i nowy publiczny {@code getX()} (klucz dochodzi). */
    @Test
    @DisplayName("eksport konta: klucze customerId i points bez zmian")
    void exportFormatIsUnchanged() {
        A account = newAccount("K-1", 0);
        orderPaid(account, new BigDecimal("50.00"));
        assertEquals("{\"customerId\":\"K-1\",\"points\":5}", PropertyExport.toJson(account));
    }
}
