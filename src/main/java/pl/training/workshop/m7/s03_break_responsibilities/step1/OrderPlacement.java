package pl.training.workshop.m7.s03_break_responsibilities.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m7.s03_break_responsibilities.Confirmation;
import pl.training.workshop.m7.s03_break_responsibilities.Mailer;
import pl.training.workshop.m7.s03_break_responsibilities.OrderPlacing;
import pl.training.workshop.m7.s03_break_responsibilities.OrderRequest;
import pl.training.workshop.m7.s03_break_responsibilities.OrderStore;
import pl.training.workshop.m7.s03_break_responsibilities.PriceList;
import pl.training.workshop.m7.s03_break_responsibilities.RequestLine;
import pl.training.workshop.m7.s03_break_responsibilities.Stock;

/**
 * Krok 1: walidacja wydzielona do {@link OrderValidator} (Extract Class). Reszta metody bez zmian.
 */
public class OrderPlacement implements OrderPlacing {
    private final PriceList prices;
    private final Stock stock;
    private final OrderStore orders;
    private final Mailer mailer;
    private final OrderValidator validator = new OrderValidator();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderPlacement(PriceList prices, Stock stock, OrderStore orders, Mailer mailer) {
        this.prices = prices;
        this.stock = stock;
        this.orders = orders;
        this.mailer = mailer;
    }

    @Override
    public Confirmation place(OrderRequest request) {
        validator.check(request);                       // reguły obsługi klienta

        // ===== cennik (dział finansów) =====
        BigDecimal net = BigDecimal.ZERO;
        for (RequestLine line : request.lines()) {
            net = net.add(prices.priceOf(line.sku()).multiply(BigDecimal.valueOf(line.quantity())));
        }
        BigDecimal discount = BigDecimal.ZERO;
        if ("WIOSNA10".equals(request.couponCode())) {
            discount = net.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal total = net.subtract(discount);

        // ===== rezerwacja i zapis: jedna transakcja - albo oba, albo nic =====
        List<RequestLine> reserved = new ArrayList<>();
        try {
            for (RequestLine line : request.lines()) {
                stock.reserve(line.sku(), line.quantity());
                reserved.add(line);
            }
            orders.save(request.customerEmail(), total);
        } catch (RuntimeException e) {
            for (RequestLine line : reserved) {
                stock.release(line.sku(), line.quantity());
            }
            throw e;
        }

        // ===== wiadomość (dział marketingu) =====
        BigDecimal sum = BigDecimal.ZERO;
        for (RequestLine line : request.lines()) {
            sum = sum.add(prices.priceOf(line.sku()).multiply(BigDecimal.valueOf(line.quantity())));
        }
        BigDecimal saved = BigDecimal.ZERO;
        if ("WIOSNA10".equals(request.couponCode())) {
            saved = sum.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
        }
        String body = "Dziękujemy za zamówienie! Do zapłaty: " + sum.subtract(saved) + " zł.";
        if (saved.signum() > 0) {
            body += " Oszczędzasz " + saved + " zł z kodem WIOSNA10.";
        }
        mailer.send(request.customerEmail(), "Potwierdzenie zamówienia", body);

        return new Confirmation(total);
    }
}
