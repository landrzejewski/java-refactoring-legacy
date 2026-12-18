package pl.training.workshop.m1.s02_feedback_loop.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m1.s02_feedback_loop.OrderProcessing;

/**
 * Przeliczenie zamówienia: odczyt linii z bazy produkcyjnej, rabat ilościowy, zapis sumy i mail do działu
 * zamówień.
 *
 * <p>Krok 1: reguła rabatu ma już własną metodę, ale prywatną i instancyjną. Test nadal musi przejść przez
 * {@link #process(String)}, a ono nie ruszy bez bazy produkcyjnej - pętla informacji zwrotnej jest tak samo długa.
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
            total = total.add(discountedLineTotal(qty, unitPrice));
        }
        db.update("update orders set total = ? where id = ?", total, orderId);
        SmtpMailer.send("zamowienia@shop.example", "Przeliczono " + orderId + ": " + total);
        return orderId + " " + total;
    }

    /**
     * Wartość linii po rabacie ilościowym. Wyodrębniona bez zmian (Extract Method): zaokrąglamy całą linię
     * po rabacie, nie cenę jednostkową i nie samą kwotę rabatu.
     */
    private BigDecimal discountedLineTotal(int qty, BigDecimal unitPrice) {
        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(qty));
        // rabat ilościowy (regulamin: od 10 sztuk)
        if (qty > 10) {
            lineTotal = lineTotal.multiply(new BigDecimal("0.95")).setScale(2, RoundingMode.HALF_UP);
        }
        return lineTotal;
    }

    /** Dotychczasowa „pętla informacji zwrotnej”: wdrożyć, uruchomić na serwerze i przeczytać konsolę. */
    public static void main(String[] args) {
        System.out.println(new OrderProcessor().process(args[0]));
    }
}
