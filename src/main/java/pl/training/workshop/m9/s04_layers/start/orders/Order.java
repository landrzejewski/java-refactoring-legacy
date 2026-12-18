package pl.training.workshop.m9.s04_layers.start.orders;

import java.math.BigDecimal;

/**
 * Zamówienie: same pola i metody dostępowe, a do tego zapis przez DAO wołane wprost.
 * Encja zna bazę danych, a reguł nie zna wcale - te są w kontrolerze.
 */
public class Order {
    private final SqlOrderDao dao;
    private String id;
    private String customerId;
    private BigDecimal total;

    public Order(SqlOrderDao dao) {
        this.dao = dao;
    }

    public void save() {
        this.id = dao.insert(customerId, total);
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }
}
