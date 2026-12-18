package pl.training.exercises.m9.ex04_returns_layers.start.returns;

import java.math.BigDecimal;

/** Zgłoszenie zwrotu: same pola i zapis przez DAO wołane wprost. Reguł nie zna - te są w kontrolerze. */
public class ReturnRequest {
    private final SqlReturnDao dao;
    private String id;
    private String orderId;
    private BigDecimal refund;

    public ReturnRequest(SqlReturnDao dao) {
        this.dao = dao;
    }

    public void save() {
        this.id = dao.insert(orderId, refund);
    }

    public String getId() {
        return id;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public BigDecimal getRefund() {
        return refund;
    }

    public void setRefund(BigDecimal refund) {
        this.refund = refund;
    }
}
