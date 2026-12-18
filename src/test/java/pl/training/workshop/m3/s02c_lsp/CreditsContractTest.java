package pl.training.workshop.m3.s02c_lsp;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Kontrakt sceny m3/s02c. Dwie części:
 * <ul>
 *   <li>{@link WalletBehaviour} - zachowanie portfela, takie samo w każdym wariancie;</li>
 *   <li>{@link SpendableCreditContract} - test kontraktowy typu bazowego: ten sam zestaw testów dla KAŻDEGO
 *       podtypu, oglądanego przez typ bazowy (slajd 3.2 „LSP: przykład naruszenia kontraktu”).</li>
 * </ul>
 */
abstract class CreditsContractTest {
    private static final BigDecimal FIFTY = new BigDecimal("50.00");

    protected abstract Wallet wallet();

    /** Hook: świeże obiekty wszystkich podtypów typu bazowego z {@code spend}, każdy z podanym saldem. */
    protected abstract List<SpendableView> spendableSubtypes(BigDecimal initialBalance);

    /**
     * Hook: podtypy, o których wiadomo, że łamią kontrakt (start, step1: {@code LockedBonusCredit}). Test
     * dokumentuje naruszenie zamiast je ukrywać; od step2 lista jest pusta.
     */
    protected abstract Set<String> knownViolations();

    @Nested
    @DisplayName("portfel")
    class WalletBehaviour {
        @Test
        @DisplayName("saldo obejmuje także zablokowany bonus")
        void totalIncludesLockedBonus() {
            Wallet wallet = wallet();
            wallet.addStoreCredit("SC1", new BigDecimal("30.00"));
            wallet.addLockedBonus("B1", new BigDecimal("20.00"));
            wallet.addStoreCredit("SC2", new BigDecimal("10.00"));
            assertEquals(new BigDecimal("60.00"), wallet.totalBalance());
        }

        /**
         * Pułapka: usunięcie {@code instanceof} w start bez zmiany hierarchii sprawia, że płatność wywołuje
         * {@code spend} na bonusie i kończy się {@code UnsupportedOperationException}.
         */
        @Test
        @DisplayName("płatność omija zablokowany bonus, nawet gdy jest pierwszy na liście")
        void paymentSkipsLockedBonus() {
            Wallet wallet = wallet();
            wallet.addLockedBonus("B1", new BigDecimal("20.00"));
            wallet.addStoreCredit("SC1", new BigDecimal("30.00"));
            wallet.addStoreCredit("SC2", new BigDecimal("10.00"));
            assertEquals(new BigDecimal("0.00"), wallet.pay(new BigDecimal("35.00")));
            assertEquals(new BigDecimal("25.00"), wallet.totalBalance());
        }

        @Test
        @DisplayName("gdy środków brakuje, zwraca kwotę do dopłaty kartą, a bonus zostaje")
        void restToPayByCard() {
            Wallet wallet = wallet();
            wallet.addStoreCredit("SC1", new BigDecimal("30.00"));
            wallet.addLockedBonus("B1", new BigDecimal("20.00"));
            assertEquals(new BigDecimal("70.00"), wallet.pay(new BigDecimal("100.00")));
            assertEquals(new BigDecimal("20.00"), wallet.totalBalance());
        }
    }

    @Nested
    @DisplayName("SpendableCreditContract: każdy podtyp przez typ bazowy")
    class SpendableCreditContract {
        @Test
        @DisplayName("warunek końcowy: saldo spada dokładnie o kwotę")
        void spendReducesBalanceByAmount() {
            for (SpendableView credit : spendableSubtypes(FIFTY)) {
                if (isKnownViolation(credit)) {
                    continue;
                }
                credit.spend(new BigDecimal("20.00"));
                assertEquals(new BigDecimal("30.00"), credit.balance(), credit.type());
            }
        }

        /** Warunek wstępny nie może być mocniejszy niż w typie bazowym: każda kwota 0 &lt; x &lt;= saldo przechodzi. */
        @Test
        @DisplayName("warunek wstępny: każda kwota przyjmowana przez typ bazowy jest przyjmowana przez podtyp")
        void acceptsEveryAmountTheBaseTypeAccepts() {
            for (String amount : List.of("0.01", "25.00", "50.00")) {
                for (SpendableView credit : spendableSubtypes(FIFTY)) {
                    if (isKnownViolation(credit)) {
                        assertThrows(UnsupportedOperationException.class, () -> credit.spend(new BigDecimal(amount)),
                                credit.type() + " - znane naruszenie: wzmocniony warunek wstępny");
                    } else {
                        assertDoesNotThrow(() -> credit.spend(new BigDecimal(amount)), credit.type() + " " + amount);
                    }
                }
            }
        }

        @Test
        @DisplayName("niezmiennik: za duża kwota to InsufficientCreditException, saldo bez zmian")
        void balanceNeverNegative() {
            for (SpendableView credit : spendableSubtypes(FIFTY)) {
                if (isKnownViolation(credit)) {
                    continue;
                }
                var error = assertThrows(InsufficientCreditException.class, () -> credit.spend(new BigDecimal("50.01")));
                assertEquals("insufficient credit: balance 50.00, requested 50.01", error.getMessage());
                assertEquals(FIFTY, credit.balance(), credit.type());
            }
        }

        /** Jak zapadka: znane naruszenie, którego już nie ma, trzeba usunąć z hooka. */
        @Test
        @DisplayName("lista znanych naruszeń jest aktualna")
        void knownViolationsAreStillThere() {
            List<String> types = spendableSubtypes(FIFTY).stream().map(SpendableView::type).toList();
            assertTrue(types.containsAll(knownViolations()), "naruszenia już usunięte - wyczyść hook: " + types);
        }
    }

    private boolean isKnownViolation(SpendableView credit) {
        return knownViolations().contains(credit.type());
    }
}
