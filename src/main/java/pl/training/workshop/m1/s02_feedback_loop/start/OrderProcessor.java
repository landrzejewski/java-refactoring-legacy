package pl.training.workshop.m1.s02_feedback_loop.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m1.s02_feedback_loop.OrderProcessing;

/**
 * Przeliczenie zamówienia: odczyt linii z bazy produkcyjnej, rabat ilościowy, zapis sumy i mail do działu
 * zamówień. Reguła rabatu jest zakopana w środku {@link #process(String)}, które bez bazy produkcyjnej nie
 * ruszy. Jedyny sposób sprawdzenia zmiany to wdrożenie i {@link #main(String[])} na serwerze („edytuj i módl się”).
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
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(qty));
            // rabat ilościowy (regulamin: od 10 sztuk)
            if (qty > 10) {
                lineTotal = lineTotal.multiply(new BigDecimal("0.95")).setScale(2, RoundingMode.HALF_UP);
            }
            total = total.add(lineTotal);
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
