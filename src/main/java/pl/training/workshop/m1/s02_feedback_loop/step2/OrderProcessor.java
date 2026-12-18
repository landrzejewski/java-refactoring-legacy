package pl.training.workshop.m1.s02_feedback_loop.step2;

import java.math.BigDecimal;
import java.util.List;

import pl.training.workshop.m1.s02_feedback_loop.OrderProcessing;

/**
 * Przeliczenie zamówienia: odczyt linii z bazy produkcyjnej, rabat ilościowy, zapis sumy i mail do działu
 * zamówień.
 *
 * <p>Krok 2: reguła rabatu przeniesiona do {@link BulkDiscount}. {@code process()} nadal wymaga bazy
 * produkcyjnej, ale reguła już nie - tę część da się sprawdzić w sekundach („zabezpiecz i modyfikuj”).
 */
public class OrderProcessor implements OrderProcessing {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderProcessor() {
    }

    @Override
    public String process(String orderId) {
        ProductionDb db = ProductionDb.connect();
        List<Object[]> lines = db.query("select qty, unit_price from order_lines where order_id = ?", orderId);
        BigDecimal total = BigDecimal.ZERO;
        for (Object[] line : lines) {
            int qty = (Integer) line[0];
            BigDecimal unitPrice = (BigDecimal) line[1];
            total = total.add(BulkDiscount.lineTotal(qty, unitPrice));
        }
        db.update("update orders set total = ? where id = ?", total, orderId);
        SmtpMailer.send("zamowienia@shop.example", "Przeliczono " + orderId + ": " + total);
        return orderId + " " + total;
    }

    /** Dotychczasowa „pętla informacji zwrotnej”: wdrożyć, uruchomić na serwerze i przeczytać konsolę. */
    public static void main(String[] args) {
        System.out.println(new OrderProcessor().process(args[0]));
    }
}
