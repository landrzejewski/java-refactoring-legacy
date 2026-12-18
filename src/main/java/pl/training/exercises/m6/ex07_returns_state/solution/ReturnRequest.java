package pl.training.exercises.m6.ex07_returns_state.solution;

import java.math.BigDecimal;

import pl.training.exercises.m6.ex07_returns_state.RefundGateway;
import pl.training.exercises.m6.ex07_returns_state.ReturnOperations;
import pl.training.exercises.m6.ex07_returns_state.ReturnStatus;

/**
 * Rozwiązanie: Kontekst. Trzyma dane zgłoszenia i bieżący stan, a każdą operację przekazuje stanowi.
 * Reguły przejść są w {@link ReturnState}.
 */
public class ReturnRequest implements ReturnOperations {
    private final String id;
    private final BigDecimal amount;
    private final RefundGateway gateway;
    private ReturnState state = ReturnState.REQUESTED;
    private String rejectionReason;

    public ReturnRequest(String id, BigDecimal amount, RefundGateway gateway) {
        this.id = id;
        this.amount = amount;
        this.gateway = gateway;
    }

    @Override
    public void approve() {
        state = state.approve(this);
    }

    @Override
    public void reject(String reason) {
        state = state.reject(this, reason);
    }

    @Override
    public void receive() {
        state = state.receive(this);
    }

    @Override
    public void refund() {
        state = state.refund(this);
    }

    @Override
    public ReturnStatus status() {
        return state.status();
    }

    @Override
    public String rejectionReason() {
        return rejectionReason;
    }

    String id() {
        return id;
    }

    void payBack() {
        gateway.refund(id, amount);
    }

    void recordRejection(String reason) {
        rejectionReason = reason;
    }
}
