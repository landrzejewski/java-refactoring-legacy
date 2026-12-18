package pl.training.exercises.m8.ex01c_payment_plan;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;
import pl.training.exercises.m8.ex01c_payment_plan.PaymentResponse.Decision;

/**
 * Kontrakt płatności widziany przez klienta i bramkę: decyzja starej reguły, karta obciążona co najwyżej raz,
 * potwierdzenie po obciążeniu. Raport rozbieżności zbiera {@link #reportLog}; sprawdza go tylko
 * {@code SolutionTest}, bo raportowanie to nowa funkcja.
 */
abstract class PaymentPlanContractTest {
    protected final EventLog log = new EventLog();
    protected final EventLog reportLog = new EventLog();

    protected final Payments payments = payments(
            (orderId, amount) -> log.record("charge " + orderId + " " + amount),
            orderId -> log.record("review " + orderId),
            (customerId, orderId) -> log.record("receipt " + customerId + " " + orderId),
            new MismatchReport() {
                @Override
                public void mismatch(Order order, PaymentPlan legacy, PaymentPlan shadow) {
                    reportLog.record("mismatch " + order.orderId() + " " + legacy.response().decision()
                            + " vs " + shadow.response().decision());
                }

                @Override
                public void failure(Order order, RuntimeException error) {
                    reportLog.record("failure " + order.orderId() + " " + error.getMessage());
                }
            });

    /** Hook: punkt wejścia {@code PaymentApplication.create(...)}. */
    protected abstract Payments payments(PaymentGateway gateway, ReviewQueue reviewQueue, Receipts receipts,
            MismatchReport report);

    protected static Order order(String amount, String country) {
        return new Order("ZAM-1", "C1", new BigDecimal(amount), country);
    }

    @Test
    @DisplayName("zwykła płatność: obciążenie, potem potwierdzenie, dokładnie raz")
    void acceptedChargesOnceThenSendsReceipt() {
        assertEquals(Decision.ACCEPTED, payments.handle(order("120.00", "PL")).decision());
        assertEquals(List.of("charge ZAM-1 120.00", "receipt C1 ZAM-1"), log.events());
    }

    @Test
    @DisplayName("granica: 5000.00 jest jeszcze przyjmowane, 5000.01 idzie do weryfikacji bez obciążenia")
    void reviewAboveFiveThousand() {
        assertEquals(Decision.ACCEPTED, payments.handle(order("5000.00", "PL")).decision());
        assertEquals(Decision.REVIEW, payments.handle(order("5000.01", "PL")).decision());
        assertEquals(List.of("charge ZAM-1 5000.00", "receipt C1 ZAM-1", "review ZAM-1"), log.events());
    }

    @Test
    @DisplayName("kraj zablokowany przez starą regułę: odmowa bez żadnych skutków")
    void blockedCountryRejected() {
        assertEquals(Decision.REJECTED, payments.handle(order("120.00", "KP")).decision());
        assertEquals(List.of(), log.events());
    }

    @Test
    @DisplayName("brak kraju karty: stara reguła przyjmuje płatność")
    void missingCountryAccepted() {
        assertEquals(Decision.ACCEPTED, payments.handle(order("120.00", null)).decision());
        assertEquals(1, log.count("charge"));
    }

    @Test
    @DisplayName("kraj, który blokuje dopiero nowa reguła: klient dostaje decyzję starej i jedno obciążenie")
    void newSanctionsDoNotReachClientYet() {
        assertEquals(Decision.ACCEPTED, payments.handle(order("120.00", "IR")).decision());
        assertEquals(List.of("charge ZAM-1 120.00", "receipt C1 ZAM-1"), log.events());
    }
}
