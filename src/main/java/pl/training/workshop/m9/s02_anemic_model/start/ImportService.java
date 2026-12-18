package pl.training.workshop.m9.s02_anemic_model.start;

import java.math.BigDecimal;

/** Import zamówień z pliku partnera: dopisuje pozycję bez żadnych sprawdzeń i zapomina o sumie. */
public class ImportService {

    public void importLine(Order order, String sku, int quantity, BigDecimal unitPrice) {
        order.getLines().add(new OrderLine(sku, quantity, unitPrice));
    }
}
