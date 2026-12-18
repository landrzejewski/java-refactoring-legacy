package pl.training.workshop.m7.s03_break_responsibilities.step4;

import java.math.BigDecimal;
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
 * Krok 4: części przekazywane przez konstruktor, a {@code place} tylko koordynuje: ustala kolejność kroków
 * i przekazuje między nimi wyniki, ale nie zawiera reguł żadnego działu (slajd 7.3).
 *
 * <p>Rezerwacja i zapis zostały razem w {@link #reserveAndSave}: to jedna transakcja, której podział
 * nie może rozciąć. Nie są osobną odpowiedzialnością żadnego działu, więc nie dostały własnej klasy.
 */
public class OrderPlacement implements OrderPlacing {
    private final OrderValidator validator;
    private final Pricing pricing;
    private final OrderNotifier notifier;
    private final Stock stock;
    private final OrderStore orders;

    /** Punkt wejścia używany przez testy i dotychczasowych klientów - nie zmieniaj sygnatury. */
    public OrderPlacement(PriceList prices, Stock stock, OrderStore orders, Mailer mailer) {
        this(new OrderValidator(), new Pricing(prices), new OrderNotifier(mailer), stock, orders);
    }

    OrderPlacement(OrderValidator validator, Pricing pricing, OrderNotifier notifier, Stock stock, OrderStore orders) {
        this.validator = validator;
        this.pricing = pricing;
        this.notifier = notifier;
        this.stock = stock;
        this.orders = orders;
    }

    @Override
    public Confirmation place(OrderRequest request) {
        validator.check(request);                        // reguły obsługi klienta
        Price price = pricing.priceOf(request);          // reguły działu finansów
        reserveAndSave(request, price.total());          // jedna transakcja
        notifier.orderPlaced(request, price);            // treść wiadomości (dział marketingu)
        return new Confirmation(price.total());
    }

    // rezerwacja i zapis: albo oba, albo nic
    private void reserveAndSave(OrderRequest request, BigDecimal total) {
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
    }
}
