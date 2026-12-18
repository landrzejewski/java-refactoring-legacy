package pl.training.exercises.m9.ex07_loyalty_account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Niezmienniki konta lojalnościowego Anny: saldo nigdy ujemne, najwyżej 200 punktów wykorzystanych dziennie.
 * Start ma luki na ścieżkach kasy i infolinii (charakteryzuje je hook {@link #everyPathEnforcesInvariants()})
 * i gubi równoczesne zmiany (hook {@link #detectsConcurrentModification()}).
 */
abstract class LoyaltyAccountContractTest {
    private static final String ANNA = "anna";

    private final MutableClock clock = new MutableClock(Instant.parse("2026-12-18T10:00:00Z"));
    private LoyaltyAccounts accounts;
    private Runnable concurrentChange;
    private int remainingInterleavings;
    private int interleavings;
    private boolean interleaving;

    /** Druga „sesja”: wykonuje się między wczytaniem a zapisem konta przez pierwszą. */
    private final BeforeSave beforeSave = customerId -> {
        if (concurrentChange != null && !interleaving && remainingInterleavings > 0) {
            interleaving = true;
            remainingInterleavings--;
            interleavings++;
            try {
                concurrentChange.run();
            } finally {
                interleaving = false;
            }
        }
    };

    /** Hook wariantu: punkt wejścia (konstruktor {@code LoyaltyApp}). */
    protected abstract LoyaltyAccounts newAccounts(Clock clock, BeforeSave beforeSave);

    /** W rozwiązaniu: obie ścieżki pilnują obu niezmienników. W start - luki. */
    protected boolean everyPathEnforcesInvariants() {
        return false;
    }

    /** W rozwiązaniu: zapis z wersją i ograniczone ponowienie z przeładowaniem. */
    protected boolean detectsConcurrentModification() {
        return false;
    }

    @BeforeEach
    void createAccounts() {
        accounts = newAccounts(clock, beforeSave);
    }

    @Nested
    @DisplayName("saldo (kasa)")
    class Balance {
        @Test
        @DisplayName("naliczenie i wykorzystanie zmieniają saldo")
        void earnAndRedeem() {
            accounts.earn(ANNA, 300);
            accounts.redeemAtCheckout(ANNA, 120);
            assertEquals(180, accounts.balance(ANNA));
        }

        /** Łapie odwrócenie porównania: wykorzystanie całego salda jest dozwolone. */
        @Test
        @DisplayName("można wykorzystać dokładnie całe saldo")
        void redeemWholeBalance() {
            accounts.earn(ANNA, 150);
            accounts.redeemAtCheckout(ANNA, 150);
            assertEquals(0, accounts.balance(ANNA));
        }

        @Test
        @DisplayName("brak punktów: wyjątek, saldo bez zmian")
        void insufficientPoints() {
            accounts.earn(ANNA, 100);
            var error = assertThrows(InsufficientPoints.class, () -> accounts.redeemAtCheckout(ANNA, 101));
            assertEquals("account anna has insufficient points", error.getMessage());
            assertEquals(100, accounts.balance(ANNA));
        }

        /** Łapie zmianę kolejności strażników: przy obu naruszeniach błędem jest brak punktów. */
        @Test
        @DisplayName("brak punktów i przekroczony limit naraz: InsufficientPoints, bo saldo sprawdzamy najpierw")
        void balanceCheckComesFirst() {
            accounts.earn(ANNA, 100);
            assertThrows(InsufficientPoints.class, () -> accounts.redeemAtCheckout(ANNA, 250));
        }
    }

    @Nested
    @DisplayName("limit dzienny (infolinia)")
    class DailyLimit {
        @Test
        @DisplayName("200 punktów dziennie przechodzi, 201. już nie")
        void limitBoundary() {
            accounts.earn(ANNA, 500);
            accounts.redeemByHotline(ANNA, 150);
            accounts.redeemByHotline(ANNA, 50);
            var error = assertThrows(DailyLimitExceeded.class, () -> accounts.redeemByHotline(ANNA, 1));
            assertEquals("account anna exceeds the daily redemption limit", error.getMessage());
            assertEquals(300, accounts.balance(ANNA));
        }

        /** Łapie „zmień, potem sprawdź”: odrzucone wykorzystanie nie może zjeść części limitu. */
        @Test
        @DisplayName("odrzucone wykorzystanie nie zużywa limitu")
        void rejectedRedemptionDoesNotUseLimit() {
            accounts.earn(ANNA, 500);
            accounts.redeemByHotline(ANNA, 150);
            assertThrows(DailyLimitExceeded.class, () -> accounts.redeemByHotline(ANNA, 100));
            accounts.redeemByHotline(ANNA, 50);
            assertEquals(300, accounts.balance(ANNA));
        }

        @Test
        @DisplayName("następnego dnia limit liczy się od zera")
        void limitResetsNextDay() {
            accounts.earn(ANNA, 500);
            accounts.redeemByHotline(ANNA, 200);
            clock.advance(Duration.ofDays(1));
            accounts.redeemByHotline(ANNA, 200);
            assertEquals(100, accounts.balance(ANNA));
        }
    }

    @Nested
    @DisplayName("luki ścieżek wejścia (w start)")
    class Gaps {
        @Test
        @DisplayName("kasa nie przekroczy limitu dziennego")
        void checkoutRespectsDailyLimit() {
            accounts.earn(ANNA, 500);
            accounts.redeemAtCheckout(ANNA, 150);
            if (everyPathEnforcesInvariants()) {
                assertThrows(DailyLimitExceeded.class, () -> accounts.redeemAtCheckout(ANNA, 100));
                assertEquals(350, accounts.balance(ANNA));
            } else {
                accounts.redeemAtCheckout(ANNA, 100); // luka: kasa nie zna limitu
                assertEquals(250, accounts.balance(ANNA));
            }
        }

        @Test
        @DisplayName("infolinia nie zejdzie poniżej zera")
        void hotlineKeepsBalanceNonNegative() {
            accounts.earn(ANNA, 50);
            if (everyPathEnforcesInvariants()) {
                assertThrows(InsufficientPoints.class, () -> accounts.redeemByHotline(ANNA, 80));
                assertEquals(50, accounts.balance(ANNA));
            } else {
                accounts.redeemByHotline(ANNA, 80); // luka: infolinia nie sprawdza salda
                assertEquals(-30, accounts.balance(ANNA));
            }
        }

        @Test
        @DisplayName("limit jest wspólny dla kasy i infolinii")
        void limitIsSharedBetweenChannels() {
            accounts.earn(ANNA, 500);
            accounts.redeemAtCheckout(ANNA, 150);
            assertThrows(DailyLimitExceeded.class, () -> accounts.redeemByHotline(ANNA, 100));
        }
    }

    @Nested
    @DisplayName("dwie sesje zmieniają to samo konto")
    class Concurrency {
        /**
         * Saldo 100. Sesja A chce wykorzystać 80, sesja B między wczytaniem a zapisem A wykorzystuje 60.
         * Każda osobno mieści się w saldzie. Bez wersji zapis A nadpisuje B: klient wykorzystał 140 punktów,
         * a saldo pokazuje 20. Z wersją A dostaje konflikt, przeładowuje konto i widzi saldo 40.
         */
        @Test
        @DisplayName("lost update w start, InsufficientPoints po przeładowaniu w rozwiązaniu")
        void concurrentRedemptionsRespectBalance() {
            accounts.earn(ANNA, 100);
            concurrentChange = () -> accounts.redeemAtCheckout(ANNA, 60);
            remainingInterleavings = 1;

            if (detectsConcurrentModification()) {
                assertThrows(InsufficientPoints.class, () -> accounts.redeemAtCheckout(ANNA, 80));
                assertEquals(40, accounts.balance(ANNA));
            } else {
                accounts.redeemAtCheckout(ANNA, 80);
                assertEquals(20, accounts.balance(ANNA)); // wykorzystanie B zginęło
            }
        }

        @Test
        @DisplayName("konflikt rozwiązany ponowieniem: obie zmiany widać w saldzie")
        void retryKeepsBothChanges() {
            accounts.earn(ANNA, 100);
            concurrentChange = () -> accounts.redeemAtCheckout(ANNA, 60);
            remainingInterleavings = 1;

            accounts.redeemAtCheckout(ANNA, 30);

            assertEquals(detectsConcurrentModification() ? 10 : 70, accounts.balance(ANNA));
        }

        /** Łapie nieograniczone ponawianie. */
        @Test
        @DisplayName("ponowienia są ograniczone do 3 prób")
        void retriesAreBounded() {
            accounts.earn(ANNA, 100);
            concurrentChange = () -> accounts.earn(ANNA, 1);
            remainingInterleavings = 10;

            if (detectsConcurrentModification()) {
                assertThrows(ConcurrentModification.class, () -> accounts.redeemAtCheckout(ANNA, 30));
                assertEquals(3, interleavings);
                assertEquals(103, accounts.balance(ANNA));
            } else {
                accounts.redeemAtCheckout(ANNA, 30);
                assertEquals(1, interleavings);
                assertEquals(70, accounts.balance(ANNA)); // naliczenie B zginęło
            }
        }
    }
}
