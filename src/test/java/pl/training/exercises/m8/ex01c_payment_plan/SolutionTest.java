package pl.training.exercises.m8.ex01c_payment_plan;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Rozwiązanie: kontrakt plus raport weryfikacji w cieniu (nowa funkcja, więc osobne testy). */
@DisplayName("m8/ex01c solution")
final class SolutionTest extends PaymentPlanContractTest {
    @Override
    protected Payments payments(PaymentGateway gateway, ReviewQueue reviewQueue, Receipts receipts,
            MismatchReport report) {
        return pl.training.exercises.m8.ex01c_payment_plan.solution.PaymentApplication.create(gateway, reviewQueue, receipts, report);
    }

    @Test
    @DisplayName("zgodne plany nie trafiają do raportu")
    void matchingPlansAreNotReported() {
        payments.handle(order("120.00", "PL"));
        assertEquals(List.of(), reportLog.events());
    }

    @Test
    @DisplayName("granica 5000.00: rozbieżność w raporcie, karta obciążona raz według starej decyzji")
    void boundaryMismatchIsReported() {
        payments.handle(order("5000.00", "PL"));
        assertEquals(List.of("mismatch ZAM-1 ACCEPTED vs REVIEW"), reportLog.events());
        assertEquals(List.of("charge ZAM-1 5000.00", "receipt C1 ZAM-1"), log.events());
    }

    @Test
    @DisplayName("wyjątek nowej reguły trafia do raportu, klient dostaje starą decyzję")
    void newRuleFailureIsReported() {
        payments.handle(order("120.00", null));
        assertEquals(List.of("failure ZAM-1 country required"), reportLog.events());
        assertEquals(1, log.count("charge"));
    }

    @Test
    @DisplayName("nowe sankcje: rozbieżność ACCEPTED vs REJECTED - do decyzji właściciela reguły")
    void newSanctionsAreReported() {
        payments.handle(order("120.00", "IR"));
        assertEquals(List.of("mismatch ZAM-1 ACCEPTED vs REJECTED"), reportLog.events());
    }
}
