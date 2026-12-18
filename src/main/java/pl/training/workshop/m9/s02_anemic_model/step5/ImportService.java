package pl.training.workshop.m9.s02_anemic_model.step5;

import java.math.BigDecimal;

/**
 * Import zamówień z pliku partnera. Od kroku 3 przez {@link Order#addLine}: obowiązują reguły zamówienia,
 * a suma jest aktualizowana (zmiana zachowania, osobny commit).
 */
public class ImportService {

    public void importLine(Order order, String sku, int quantity, BigDecimal unitPrice) {
        order.addLine(sku, quantity, unitPrice);
    }
}
