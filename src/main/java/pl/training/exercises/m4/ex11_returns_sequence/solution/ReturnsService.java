package pl.training.exercises.m4.ex11_returns_sequence.solution;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import pl.training.exercises.m4.ex11_returns_sequence.Mailer;
import pl.training.exercises.m4.ex11_returns_sequence.RefundGateway;
import pl.training.exercises.m4.ex11_returns_sequence.ReturnsDesk;

/**
 * Rozwiązanie po sześciu krokach: testy charakteryzujące, nazwy i stałe, wyodrębnione metody, wklejone
 * zmienne {@code a} i {@code l}, reguły w {@link OrderLine} i {@link ReturnReason}, prywatny stan pozycji.
 * Kolejność skutków bez zmian: zwrot w bramce, zapis zwrotu, stan magazynu, mail, numer.
 */
public class ReturnsService implements ReturnsDesk {
    private static final BigDecimal RETURN_SHIPPING_FEE = new BigDecimal("9.99");

    private final RefundGateway gateway;
    private final Mailer mailer;
    private final Map<String, OrderLine> lines = new HashMap<>();
    private final Map<String, Integer> stock = new HashMap<>();
    private int returnSequence;

    public ReturnsService(RefundGateway gateway, Mailer mailer) {
        this.gateway = gateway;
        this.mailer = mailer;
    }

    @Override
    public void addOrderLine(String orderId, String customerEmail, String sku, int quantity, BigDecimal paidUnitPrice,
            LocalDate deliveredAt) {
        lines.put(key(orderId, sku), new OrderLine(customerEmail, quantity, paidUnitPrice, deliveredAt));
    }

    @Override
    public void addStock(String sku, int stock) {
        this.stock.put(sku, stock);
    }

    @Override
    public String processReturn(String orderId, String sku, int quantity, String reason, LocalDate today) {
        OrderLine line = returnableLine(orderId, sku, quantity);
        boolean defect = ReturnReason.isDefect(reason);
        if (!defect && !line.isWithinReturnPeriod(today)) {
            throw new IllegalStateException("minął termin zwrotu dla " + orderId);
        }
        BigDecimal refund = refundAmount(line, quantity, defect);
        if (!gateway.refund(orderId, refund)) {
            throw new IllegalStateException("bramka odrzuciła zwrot dla " + orderId);
        }
        line.registerReturn(quantity);
        if (!defect) {
            restock(sku, quantity);
        }
        mailer.send(line.email(), "Zwrot " + orderId, "Zwrócimy " + refund + " zł za " + quantity + " x " + sku);
        returnSequence++;
        return "ZWR-" + returnSequence;
    }

    private OrderLine returnableLine(String orderId, String sku, int quantity) {
        OrderLine line = lines.get(key(orderId, sku));
        if (line == null) {
            throw new IllegalArgumentException("nieznana pozycja " + key(orderId, sku));
        }
        if (!line.canReturn(quantity)) {
            throw new IllegalArgumentException("niepoprawna liczba sztuk: " + quantity);
        }
        return line;
    }

    /** Reklamacja: pełna kwota. Zwrot bez wady: kwota pomniejszona o opłatę za odesłanie, nie mniej niż zero. */
    private BigDecimal refundAmount(OrderLine line, int quantity, boolean defect) {
        BigDecimal value = line.valueOf(quantity);
        return defect ? value : value.subtract(RETURN_SHIPPING_FEE).max(BigDecimal.ZERO);
    }

    private void restock(String sku, int quantity) {
        stock.put(sku, stock.get(sku) + quantity);
    }

    private static String key(String orderId, String sku) {
        return orderId + "/" + sku;
    }

    @Override
    public int stockOf(String sku) {
        return stock.get(sku);
    }
}
