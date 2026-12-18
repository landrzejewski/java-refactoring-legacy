package pl.training.exercises.m4.ex11_returns_sequence.start;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import pl.training.exercises.m4.ex11_returns_sequence.Mailer;
import pl.training.exercises.m4.ex11_returns_sequence.RefundGateway;
import pl.training.exercises.m4.ex11_returns_sequence.ReturnsDesk;

/** Dział zwrotów. Tu pracujesz. Nie zmieniaj konstruktora - używają go testy. */
public class ReturnsService implements ReturnsDesk {
    private final RefundGateway gateway;
    private final Mailer mailer;
    private final Map<String, OrderLine> lines = new HashMap<>();
    private final Map<String, Integer> stock = new HashMap<>();
    private int seq;

    public ReturnsService(RefundGateway gateway, Mailer mailer) {
        this.gateway = gateway;
        this.mailer = mailer;
    }

    @Override
    public void addOrderLine(String orderId, String customerEmail, String sku, int quantity, BigDecimal paidUnitPrice,
            LocalDate deliveredAt) {
        OrderLine l = new OrderLine();
        l.orderId = orderId;
        l.email = customerEmail;
        l.sku = sku;
        l.qty = quantity;
        l.price = paidUnitPrice;
        l.deliveredAt = deliveredAt;
        lines.put(orderId + "/" + sku, l);
    }

    @Override
    public void addStock(String sku, int stock) {
        this.stock.put(sku, stock);
    }

    @Override
    public String processReturn(String oid, String s, int q, String r, LocalDate d) {
        OrderLine l = lines.get(oid + "/" + s);
        if (l == null) {
            throw new IllegalArgumentException("nieznana pozycja " + oid + "/" + s);
        }
        if (q <= 0 || q > l.qty - l.returned) {
            throw new IllegalArgumentException("niepoprawna liczba sztuk: " + q);
        }
        // termin: 14 dni od doręczenia, reklamacja bez terminu
        if (!r.equals("WADA") && !l.deliveredAt.plusDays(14).isAfter(d)) {
            throw new IllegalStateException("minął termin zwrotu dla " + oid);
        }
        BigDecimal a = l.price.multiply(BigDecimal.valueOf(q));
        // opłata za odesłanie, gdy towar nie jest wadliwy
        if (!r.equals("WADA")) {
            a = a.subtract(new BigDecimal("9.99")).max(BigDecimal.ZERO);
        }
        if (!gateway.refund(oid, a)) {
            throw new IllegalStateException("bramka odrzuciła zwrot dla " + oid);
        }
        l.returned = l.returned + q;
        // wadliwy towar nie wraca na stan
        if (!r.equals("WADA")) {
            stock.put(s, stock.get(s) + q);
        }
        mailer.send(l.email, "Zwrot " + oid, "Zwrócimy " + a + " zł za " + q + " x " + s);
        seq++;
        return "ZWR-" + seq;
    }

    @Override
    public int stockOf(String sku) {
        return stock.get(sku);
    }
}
