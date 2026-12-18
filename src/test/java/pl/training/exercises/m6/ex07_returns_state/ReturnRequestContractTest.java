package pl.training.exercises.m6.ex07_returns_state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Tabela przejść zgłoszenia zwrotu. Wspólna dla start (Twój kod) i solution.
 *
 * <pre>
 * | etap / operacja | approve  | reject             | receive  | refund             |
 * | REQUESTED       | APPROVED | REJECTED + powód   | błąd     | błąd               |
 * | APPROVED        | błąd     | REJECTED + powód   | RECEIVED | błąd               |
 * | RECEIVED        | błąd     | błąd               | błąd     | zwrot, REFUNDED    |
 * | REJECTED        | błąd     | błąd               | błąd     | błąd               |
 * | REFUNDED        | błąd     | błąd               | błąd     | błąd               |
 * </pre>
 */
abstract class ReturnRequestContractTest {
    private final EventLog log = new EventLog();
    private boolean gatewayDown;

    private final RefundGateway gateway = (id, amount) -> {
        if (gatewayDown) {
            throw new IllegalStateException("gateway unavailable");
        }
        log.record("refund " + id + " " + amount);
    };

    protected abstract ReturnOperations newReturn(String id, BigDecimal amount, RefundGateway gateway);

    private ReturnOperations requested() {
        return newReturn("R7", new BigDecimal("49.90"), gateway);
    }

    private ReturnOperations approved() {
        ReturnOperations request = requested();
        request.approve();
        return request;
    }

    private ReturnOperations received() {
        ReturnOperations request = approved();
        request.receive();
        return request;
    }

    private static void assertRejected(Runnable operation, String message) {
        assertEquals(message, assertThrows(IllegalStateException.class, operation::run).getMessage());
    }

    @Nested
    @DisplayName("REQUESTED")
    class Requested {
        @Test
        @DisplayName("approve przechodzi do APPROVED")
        void approveMovesToApproved() {
            ReturnOperations request = requested();
            request.approve();
            assertEquals(ReturnStatus.APPROVED, request.status());
        }

        @Test
        @DisplayName("reject zapisuje powód i przechodzi do REJECTED")
        void rejectRecordsReason() {
            ReturnOperations request = requested();
            request.reject("towar używany");
            assertEquals(ReturnStatus.REJECTED, request.status());
            assertEquals("towar używany", request.rejectionReason());
        }

        @Test
        @DisplayName("receive jest niedozwolone przed zatwierdzeniem")
        void receiveIsRejected() {
            assertRejected(requested()::receive, "return R7: cannot receive when REQUESTED");
        }

        @Test
        @DisplayName("refund jest niedozwolone i nie woła bramki")
        void refundIsRejectedWithoutTouchingGateway() {
            assertRejected(requested()::refund, "return R7: cannot refund when REQUESTED");
            assertEquals(List.of(), log.events());
        }
    }

    @Nested
    @DisplayName("APPROVED")
    class Approved {
        @Test
        @DisplayName("ponowne approve jest niedozwolone")
        void secondApproveIsRejected() {
            assertRejected(approved()::approve, "return R7: cannot approve when APPROVED");
        }

        @Test
        @DisplayName("reject jest nadal dozwolone i zapisuje powód")
        void rejectIsStillAllowed() {
            ReturnOperations request = approved();
            request.reject("brak paragonu");
            assertEquals(ReturnStatus.REJECTED, request.status());
            assertEquals("brak paragonu", request.rejectionReason());
        }

        @Test
        @DisplayName("receive przechodzi do RECEIVED bez powodu odrzucenia")
        void receiveMovesToReceived() {
            ReturnOperations request = approved();
            request.receive();
            assertEquals(ReturnStatus.RECEIVED, request.status());
            assertNull(request.rejectionReason());
        }
    }

    @Nested
    @DisplayName("RECEIVED")
    class Received {
        @Test
        @DisplayName("refund wypłaca pieniądze raz i przechodzi do REFUNDED")
        void refundPaysBackOnceAndMovesToRefunded() {
            ReturnOperations request = received();
            request.refund();
            assertEquals(ReturnStatus.REFUNDED, request.status());
            assertEquals(List.of("refund R7 49.90"), log.events());
        }

        @Test
        @DisplayName("awaria bramki zostawia RECEIVED - zwrot można ponowić")
        void gatewayFailureKeepsReceived() {
            gatewayDown = true;
            ReturnOperations request = received();
            assertThrows(IllegalStateException.class, request::refund);
            assertEquals(ReturnStatus.RECEIVED, request.status());
        }

        @Test
        @DisplayName("reject po przyjęciu paczki jest niedozwolone")
        void rejectIsNoLongerAllowed() {
            assertRejected(() -> received().reject("x"), "return R7: cannot reject when RECEIVED");
        }
    }

    @Nested
    @DisplayName("etapy końcowe")
    class Final {
        @Test
        @DisplayName("REFUNDED odrzuca ponowne refund i approve, a bramka płaci tylko raz")
        void refundedAcceptsNothing() {
            ReturnOperations request = received();
            request.refund();
            assertRejected(request::refund, "return R7: cannot refund when REFUNDED");
            assertRejected(request::approve, "return R7: cannot approve when REFUNDED");
            assertEquals(1, log.count("refund"));
        }

        @Test
        @DisplayName("REJECTED odrzuca approve, reject i receive i zachowuje pierwszy powód")
        void rejectedAcceptsNothing() {
            ReturnOperations request = requested();
            request.reject("x");
            assertRejected(request::approve, "return R7: cannot approve when REJECTED");
            assertRejected(() -> request.reject("y"), "return R7: cannot reject when REJECTED");
            assertRejected(request::receive, "return R7: cannot receive when REJECTED");
            assertEquals("x", request.rejectionReason());
        }
    }
}
