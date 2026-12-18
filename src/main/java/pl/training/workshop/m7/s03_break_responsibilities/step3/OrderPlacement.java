package pl.training.workshop.m7.s03_break_responsibilities.step3;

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
 * Krok 3: wiadomość wydzielona do {@link OrderNotifier}, który dostaje gotową {@link Price}.
 * Drugie liczenie sumy i rabatu zniknęło. Wiadomość jest wysyłana jak dotąd: po udanej wycenie i zapisie.
 */
public class OrderPlacement implements OrderPlacing {
    private final Stock stock;
    private final OrderStore orders;
    private final OrderValidator validator = new OrderValidator();
    private final Pricing pricing;
    private final OrderNotifier notifier;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderPlacement(PriceList prices, Stock stock, OrderStore orders, Mailer mailer) {
        this.stock = stock;
        this.orders = orders;
        this.pricing = new Pricing(prices);
        this.notifier = new OrderNotifier(mailer);
    }

    @Override
    public Confirmation place(OrderRequest request) {
        validator.check(request);                       // reguły obsługi klienta

        Price price = pricing.priceOf(request);         // reguły działu finansów

        // ===== rezerwacja i zapis: jedna transakcja - albo oba, albo nic =====
        List<RequestLine> reserved = new ArrayList<>();
        try {
            for (RequestLine line : request.lines()) {
                stock.reserve(line.sku(), line.quantity());
                reserved.add(line);
            }
            orders.save(request.customerEmail(), price.total());
        } catch (RuntimeException e) {
            for (RequestLine line : reserved) {
                stock.release(line.sku(), line.quantity());
            }
            throw e;
        }

        notifier.orderPlaced(request, price);           // treść wiadomości (dział marketingu)

        return new Confirmation(price.total());
    }
}
