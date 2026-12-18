package pl.training.exercises.m6.ex07_returns_state.start;

import java.math.BigDecimal;

import pl.training.exercises.m6.ex07_returns_state.RefundGateway;
import pl.training.exercises.m6.ex07_returns_state.ReturnOperations;
import pl.training.exercises.m6.ex07_returns_state.ReturnStatus;

/**
 * Zgłoszenie zwrotu towaru. Każda operacja sama sprawdza etap (raz {@code switch}, raz {@code if}) i sama
 * ustawia następny.
 * Tu pracujesz. Nie zmieniaj tylko sygnatury konstruktora - używają go testy.
 */
public class ReturnRequest implements ReturnOperations {
    private final String id;
    private final BigDecimal amount;
    private final RefundGateway gateway;
    private ReturnStatus status = ReturnStatus.REQUESTED;
    private String rejectionReason;

    public ReturnRequest(String id, BigDecimal amount, RefundGateway gateway) {
        this.id = id;
        this.amount = amount;
        this.gateway = gateway;
    }

    @Override
    public void approve() {
        switch (status) {
            case REQUESTED:
                status = ReturnStatus.APPROVED;
                break;
            default:
                throw new IllegalStateException("return " + id + ": cannot approve when " + status);
        }
    }

    @Override
    public void reject(String reason) {
        switch (status) {
            case REQUESTED:
            case APPROVED:
                rejectionReason = reason;
                status = ReturnStatus.REJECTED;
                break;
            default:
                throw new IllegalStateException("return " + id + ": cannot reject when " + status);
        }
    }

    @Override
    public void receive() {
        if (status != ReturnStatus.APPROVED) {
            throw new IllegalStateException("return " + id + ": cannot receive when " + status);
        }
        status = ReturnStatus.RECEIVED;
    }

    @Override
    public void refund() {
        if (status == ReturnStatus.RECEIVED) {
            gateway.refund(id, amount);
            status = ReturnStatus.REFUNDED;
            return;
        }
        throw new IllegalStateException("return " + id + ": cannot refund when " + status);
    }

    @Override
    public ReturnStatus status() {
        return status;
    }

    @Override
    public String rejectionReason() {
        return rejectionReason;
    }
}
