package pl.training.workshop.m9.s02_anemic_model.step3;

import java.math.BigDecimal;

/**
 * Panel administracyjny: obsługa dopisuje pozycję na prośbę klienta. Od kroku 3 przez {@link Order#addLine},
 * więc obowiązują te same reguły co w koszyku (zmiana zachowania, osobny commit).
 */
public class AdminPanel {

    public void addLine(Order order, String sku, int quantity, BigDecimal unitPrice) {
        order.addLine(sku, quantity, unitPrice);
    }
}
