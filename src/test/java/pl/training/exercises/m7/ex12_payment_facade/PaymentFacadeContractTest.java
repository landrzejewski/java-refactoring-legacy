package pl.training.exercises.m7.ex12_payment_facade;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/** Płatność przy kasie i stan płatności, wspólne dla start i solution. Liczymy każde wywołanie operatora. */
abstract class PaymentFacadeContractTest {
    private static final BigDecimal AMOUNT = new BigDecimal("129.99");

    protected final EventLog log = new EventLog();
    private int timeoutsLeft;

    protected final PaymentGateway gateway = new PaymentGateway() {
        @Override
        public String authorize(String orderId, BigDecimal amount) {
            log.record("authorize " + orderId + " " + amount);
            if (timeoutsLeft > 0) {
                timeoutsLeft--;
                throw new GatewayTimeout("operator przeciążony");
            }
            return "AUTH-" + orderId;
        }

        @Override
        public void capture(String authorizationId) {
            log.record("capture " + authorizationId);
        }

        @Override
        public String status(String authorizationId) {
            log.record("status " + authorizationId);
            return "CAPTURED";
        }
    };

    /** Hook wariantu: kasa korzystająca z modułu płatności. */
    protected abstract String pay(PaymentGateway gateway, String orderId, BigDecimal amount);

    /** Hook wariantu: strona „Moje zamówienia”. */
    protected abstract String paymentStatus(PaymentGateway gateway, String authorizationId);

    @Test
    @DisplayName("udana płatność: jedna autoryzacja, potem obciążenie")
    void successfulPayment() {
        assertEquals("AUTH-ZAM-7", pay(gateway, "ZAM-7", AMOUNT));
        assertEquals(List.of("authorize ZAM-7 129.99", "capture AUTH-ZAM-7"), log.events());
    }

    /** Łapie usunięcie fasady: kasa woła operatora bezpośrednio, raz, i płatność przepada. */
    @Test
    @DisplayName("dwa przekroczenia czasu, trzecia próba udana - ponowienie należy do zachowania")
    void retriesTimeouts() {
        timeoutsLeft = 2;
        assertEquals("AUTH-ZAM-7", pay(gateway, "ZAM-7", AMOUNT));
        assertEquals(3, log.count("authorize"));
        assertEquals(1, log.count("capture"));
    }

    /** Łapie zmianę liczby prób przy przenoszeniu ponowienia (np. pętla {@code attempt < ATTEMPTS}). */
    @Test
    @DisplayName("po trzech przekroczeniach czasu płatność się nie udaje i nic nie jest obciążane")
    void givesUpAfterThreeAttempts() {
        timeoutsLeft = 3;
        assertEquals("FAILED", pay(gateway, "ZAM-7", AMOUNT));
        assertEquals(3, log.count("authorize"));
        assertEquals(0, log.count("capture"));
    }

    @Test
    @DisplayName("stan płatności pochodzi od operatora")
    void statusComesFromGateway() {
        assertEquals("CAPTURED", paymentStatus(gateway, "AUTH-ZAM-7"));
        assertEquals(List.of("status AUTH-ZAM-7"), log.events());
    }
}
