package pl.training.exercises.m8.ex01b_returns_api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Kontrakt API zwrotów: klient widzi te same odpowiedzi przed migracją i po niej. Data w odpowiedzi to
 * {@code dd.MM.yyyy} (nie ISO), kwota ma dwa miejsca po kropce, okno zwrotu to 30 dni włącznie.
 */
abstract class ReturnsApiContractTest {
    protected static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-18T10:00:00Z"), ZoneId.of("Europe/Warsaw"));

    protected final ReturnsDatabase db = new ReturnsDatabase();
    private ReturnsApi api;

    /** Hook: punkt wejścia {@code ReturnsApplication.api(db, clock)}. */
    protected abstract ReturnsApi api(ReturnsDatabase db, Clock clock);

    protected ReturnsApi api() {
        if (api == null) {
            api = api(db, CLOCK);
        }
        return api;
    }

    protected String call(String operation, String... params) {
        return api().handle(ReturnsRequest.of(operation, params));
    }

    protected String register(String deliveredOn, String amount) {
        return call("registerReturn", "order", "ZAM-1", "amount", amount, "deliveredOn", deliveredOn);
    }

    @Test
    @DisplayName("registerReturn odpowiada numerem i datą w formacie dd.MM.yyyy")
    void registerRespondsWithPolishDate() {
        assertEquals("OK RET-1 18.12.2026", register("2026-12-10", "49.9"));
    }

    @Test
    @DisplayName("okno zwrotu: 30 dni od dostawy jeszcze tak, 31 już nie")
    void returnWindowBoundary() {
        assertEquals("OK RET-1 18.12.2026", register("2026-11-18", "10.00"));
        assertEquals("ERR return window closed", register("2026-11-17", "10.00"));
    }

    @Test
    @DisplayName("returnStatus: numer;status;kwota z dwoma miejscami;data")
    void statusFormat() {
        register("2026-12-10", "49.9");
        assertEquals("RET-1;REGISTERED;49.90;18.12.2026", call("returnStatus", "id", "RET-1"));
        assertEquals("ERR unknown return RET-7", call("returnStatus", "id", "RET-7"));
    }

    @Test
    @DisplayName("zwrot pieniędzy działa na zgłoszeniu zarejestrowanym przez dowolną obsługę (wspólne dane)")
    void refundOnSharedData() {
        register("2026-12-10", "49.90");
        assertEquals("OK", call("refundReturn", "id", "RET-1"));
        assertEquals("RET-1;REFUNDED;49.90;18.12.2026", call("returnStatus", "id", "RET-1"));
        assertEquals("ERR cannot refund RET-1", call("refundReturn", "id", "RET-1"));
    }

    @Test
    @DisplayName("nieznana operacja dostaje odpowiedź starego systemu")
    void unknownOperation() {
        assertEquals("ERR unknown operation cancelReturn", call("cancelReturn", "id", "RET-1"));
    }
}
