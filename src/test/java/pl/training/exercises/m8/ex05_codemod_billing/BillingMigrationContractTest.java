package pl.training.exercises.m8.ex05_codemod_billing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Kontrakt zachowania: migracja wywołań nie zmienia tego, co dzieje się w bramce rozliczeń i w programie
 * lojalnościowym. Dubler {@link Billing} zapisuje {@code charge(a, m, true, false)} i {@code chargeCaptured(a, m)}
 * jako to samo zdarzenie {@code capture}, a {@code charge(a, m, false, false)} jako {@code authorize}.
 */
abstract class BillingMigrationContractTest {
    protected final EventLog log = new EventLog();

    private final Billing billing = new Billing() {
        @Override
        @SuppressWarnings("deprecation") // powód: dubler musi obsłużyć starą metodę do końca migracji
        public void charge(String account, BigDecimal amount, boolean capture, boolean recurring) {
            log.record((capture ? "capture " : "authorize ") + account + " " + amount + (recurring ? " recurring" : ""));
        }

        @Override
        public void chargeCaptured(String account, BigDecimal amount) {
            log.record("capture " + account + " " + amount);
        }
    };

    private final Loyalty loyalty = (account, points, notify, expiring) ->
            log.record("points " + account + " " + points + (notify ? " notify" : "") + (expiring ? " expiring" : ""));

    /** Hook: punkt wejścia {@code ShopBilling.create(billing, loyalty, clock)}. */
    protected abstract Checkout checkout(Billing billing, Loyalty loyalty, Clock clock);

    private Checkout checkout() {
        Clock wednesday = Clock.fixed(Instant.parse("2026-12-16T10:00:00Z"), ZoneId.of("Europe/Warsaw"));
        return checkout(billing, loyalty, wednesday);
    }

    @Test
    @DisplayName("zakup: pobranie środków, potem punkty z powiadomieniem")
    void buyCapturesThenAddsPoints() {
        checkout().buy("A1", new BigDecimal("129.99"));
        assertEquals(List.of("capture A1 129.99", "points A1 12 notify"), log.events());
    }

    @Test
    @DisplayName("rezerwacja zostaje autoryzacją - inna kombinacja flag to nie chargeCaptured")
    void reserveOnlyAuthorizes() {
        checkout().reserve("A1", new BigDecimal("50.00"));
        assertEquals(List.of("authorize A1 50.00"), log.events());
    }

    @Test
    @DisplayName("odnowienie (wywołanie rozbite na dwie linie) pobiera środki")
    void renewCaptures() {
        checkout().renew("A1", new BigDecimal("29.99"));
        assertEquals(List.of("capture A1 29.99"), log.events());
    }

    protected Checkout wednesdayCheckout() {
        return checkout();
    }
}
