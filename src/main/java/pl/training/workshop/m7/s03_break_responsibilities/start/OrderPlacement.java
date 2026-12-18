package pl.training.workshop.m7.s03_break_responsibilities.start;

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
 * Start: złożenie zamówienia w jednej metodzie, podzielonej komentarzami na sekcje.
 *
 * <p>Każda sekcja ma innego aktora: reguły walidacji ustala dział obsługi klienta, cennik dział finansów,
 * a treść wiadomości dział marketingu. Zgłoszenia wszystkich trzech działów zmieniają tę samą metodę.
 * Sekcja wiadomości liczy sumę i rabat drugi raz, po swojemu.
 */
public class OrderPlacement implements OrderPlacing {
    private final PriceList prices;
    private final Stock stock;
    private final OrderStore orders;
    private final Mailer mailer;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderPlacement(PriceList prices, Stock stock, OrderStore orders, Mailer mailer) {
        this.prices = prices;
        this.stock = stock;
        this.orders = orders;
        this.mailer = mailer;
    }

    @Override
    public Confirmation place(OrderRequest request) {
        // ===== walidacja (dział obsługi klienta) =====
        if (request.customerEmail() == null || !request.customerEmail().contains("@")) {
            throw new IllegalArgumentException("invalid email: " + request.customerEmail());
        }
        if (request.lines().isEmpty()) {
            throw new IllegalArgumentException("order has no lines");
        }
        for (RequestLine line : request.lines()) {
            if (line.quantity() <= 0 || line.quantity() > 99) {
                throw new IllegalArgumentException("invalid quantity for " + line.sku() + ": " + line.quantity());
            }
        }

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
