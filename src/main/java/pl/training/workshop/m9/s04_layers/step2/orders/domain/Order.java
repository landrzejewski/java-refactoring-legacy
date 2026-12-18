package pl.training.workshop.m9.s04_layers.step2.orders.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m9.s04_layers.step2.orders.infrastructure.SqlOrderDao;

/**
 * Zamówienie z regułami przeniesionymi z kontrolera. Reguły obowiązywałyby także w firmie prowadzącej
 * ewidencję na papierze, więc należą do dziedziny (slajd 9.4). Zapis przez {@link SqlOrderDao} jeszcze tu jest:
 * po podziale na warstwy widać to jako zależność dziedziny od infrastruktury.
 */
public class Order {
    private static final int MAX_LINES = 10;
    private static final int MAX_QUANTITY = 50;
    private static final BigDecimal DISCOUNT_THRESHOLD = new BigDecimal("500.00");
    private static final BigDecimal AFTER_DISCOUNT = new BigDecimal("0.95");

    private final SqlOrderDao dao;
    private final String customerId;
    private final List<OrderLine> lines;
    private final BigDecimal total;
    private String id;

    private Order(SqlOrderDao dao, String customerId, List<OrderLine> lines, BigDecimal total) {
        this.dao = dao;
        this.customerId = customerId;
        this.lines = lines;
        this.total = total;
    }

    /** Sprawdza reguły w tej samej kolejności co dawny kontroler i liczy wartość z rabatem. */
    public static Order place(SqlOrderDao dao, String customerId, List<OrderLine> lines) {
        if (customerId == null || customerId.isBlank()) {
            throw new OrderRejected("missing customer");
        }
        if (lines.isEmpty()) {
            throw new OrderRejected("empty order");
        }
        if (lines.size() > MAX_LINES) {
            throw new OrderRejected("too many lines");
        }
        for (OrderLine line : lines) {
            if (line.quantity() < 1 || line.quantity() > MAX_QUANTITY) {
                throw new OrderRejected("invalid quantity " + line.sku());
            }
        }
        return new Order(dao, customerId, List.copyOf(lines), totalOf(lines));
    }

    private static BigDecimal totalOf(List<OrderLine> lines) {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderLine line : lines) {
            total = total.add(line.total());
        }
        if (total.compareTo(DISCOUNT_THRESHOLD) >= 0) {
            total = total.multiply(AFTER_DISCOUNT);
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public void save() {
        this.id = dao.insert(customerId, total);
    }

    public String id() {
        return id;
    }

    public String customerId() {
        return customerId;
    }

    public List<OrderLine> lines() {
        return lines;
    }

    public BigDecimal total() {
        return total;
    }
}
