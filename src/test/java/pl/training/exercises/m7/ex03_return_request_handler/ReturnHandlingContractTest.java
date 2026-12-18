package pl.training.exercises.m7.ex03_return_request_handler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/** Kontrakt obsługi zwrotu: wynik, skutki i ich kolejność. Wspólny dla start (Twój kod) i solution. */
abstract class ReturnHandlingContractTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 3, 14);

    private final EventLog log = new EventLog();
    private boolean gatewayDown;

    private final RefundGateway gateway = (orderId, amount) -> {
        if (gatewayDown) {
            throw new IllegalStateException("gateway unavailable");
        }
        log.record("refund " + orderId + " " + amount);
    };
    private final Mailer mailer = (to, subject, body) -> log.record("mail " + to + " | " + subject + " | " + body);

    protected abstract ReturnHandling newHandler(RefundGateway gateway, Mailer mailer);

    private ReturnResult handle(ReturnRequest request) {
        return newHandler(gateway, mailer).handle(request, TODAY);
    }

    private static ReturnRequest request(String deliveredOn, ReturnedItem... items) {
        return new ReturnRequest("ZAM-7", "anna@example.com", LocalDate.parse(deliveredOn), List.of(items));
    }

    private static ReturnedItem item(String sku, int quantity, String price, boolean opened) {
        return new ReturnedItem(sku, quantity, new BigDecimal(price), opened);
    }

    @Test
    @DisplayName("zwrot z otwartym opakowaniem: 15% potrącenia na linii, najpierw wypłata, potem wiadomość")
    void refundWithRestockingFee() {
        ReturnResult result = handle(request("2026-03-10",
                item("BOOK-1", 1, "89.00", false),
                item("MUG-1", 2, "24.50", true)));          // 49.00 - 7.35
        assertEquals(new ReturnResult(new BigDecimal("130.65")), result);
        assertEquals(List.of(
                "refund ZAM-7 130.65",
                "mail anna@example.com | Zwrot ZAM-7 | Zwrot zamówienia ZAM-7 przyjęty. Oddamy 130.65 zł w ciągu"
                        + " 5 dni roboczych. Potrąciliśmy 7.35 zł za otwarte opakowania."), log.events());
    }

    @Test
    @DisplayName("bez otwartych opakowań wiadomość nie wspomina o potrąceniu")
    void refundWithoutFee() {
        handle(request("2026-03-10", item("BOOK-1", 1, "89.00", false)));
        assertEquals(List.of("refund ZAM-7 89.00", "mail anna@example.com | Zwrot ZAM-7 | Zwrot zamówienia ZAM-7"
                + " przyjęty. Oddamy 89.00 zł w ciągu 5 dni roboczych."), log.events());
    }

    /** Łapie: wiadomość licząca kwotę po swojemu (powtórzenie wiedzy po podziale). */
    @Test
    @DisplayName("wiadomość pokazuje dokładnie wypłaconą kwotę")
    void messageShowsRefundedAmount() {
        ReturnResult result = handle(request("2026-03-01", item("PHONE-1", 1, "1128.51", true)));
        assertTrue(log.eventsStartingWith("mail").getFirst().contains("Oddamy " + result.refunded() + " zł"));
    }

    @Test
    @DisplayName("granica okna zwrotu: 14. dzień po dostawie przechodzi")
    void lastDayOfReturnWindow() {
        assertEquals(new BigDecimal("89.00"), handle(request("2026-02-28", item("BOOK-1", 1, "89.00", false))).refunded());
    }

    @Test
    @DisplayName("15. dzień po dostawie: odmowa, bez wypłaty i bez wiadomości")
    void windowClosedHasNoEffects() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> handle(request("2026-02-27", item("BOOK-1", 1, "89.00", false))));
        assertEquals("return window closed: 15 days since delivery", error.getMessage());
        assertEquals(List.of(), log.events());
    }

    @Test
    @DisplayName("pusty zwrot: odmowa bez skutków")
    void emptyReturnIsRejected() {
        var error = assertThrows(IllegalArgumentException.class, () -> handle(request("2026-03-10")));
        assertEquals("nothing to return", error.getMessage());
        assertEquals(List.of(), log.events());
    }

    /** Łapie: koordynator wysyłający wiadomość przed wypłatą albo niezależnie od jej wyniku. */
    @Test
    @DisplayName("awaria bramki: wyjątek i żadnej wiadomości „oddamy pieniądze”")
    void gatewayFailureSendsNoMail() {
        gatewayDown = true;
        assertThrows(IllegalStateException.class, () -> handle(request("2026-03-10", item("BOOK-1", 1, "89.00", false))));
        assertEquals(List.of(), log.events());
    }
}
