package pl.training.workshop.m7.s03_breakresponsibilities.step3;

import java.util.Objects;
import java.util.Optional;

import pl.training.workshop.m7.s03_breakresponsibilities.BookingRequest;
import pl.training.workshop.m7.s03_breakresponsibilities.Outbox;

/**
 * Krok 3 (rozwiązanie): Extract Class dla powiadomienia, BookingDesk jako koordynator.
 *
 * Co się zmieniło: treść i wysyłka wiadomości trafiły do BookingNotifier. book() już tylko
 * składa trzy kroki: waliduj, wyceń, powiadom. Nie zawiera reguł żadnego z działów.
 *
 * Bez zmian: publiczny konstruktor BookingDesk(Outbox) i metoda book(), więc klienci
 * niczego nie zauważą. Kolejność efektów też: wiadomość wychodzi dopiero po udanej
 * walidacji i wycenie, dokładnie raz.
 *
 * Kompromis: drugi, pakietowy konstruktor przyjmuje gotowe części (np. dla testów jednostkowych).
 * Każda z trzech klas ma dziś po kilka linii. Granica ma sens, bo zmienia się na niej
 * źródło zmian (inny dział), a nie dlatego, że metoda była długa.
 */
public final class BookingDesk {
    private final BookingValidator validator;
    private final TicketPricer pricer;
    private final BookingNotifier notifier;

    public BookingDesk(Outbox outbox) {
        this(new BookingValidator(), new TicketPricer(), new BookingNotifier(outbox));
    }

    BookingDesk(BookingValidator validator, TicketPricer pricer, BookingNotifier notifier) {
        this.validator = Objects.requireNonNull(validator, "validator");
        this.pricer = Objects.requireNonNull(pricer, "pricer");
        this.notifier = Objects.requireNonNull(notifier, "notifier");
    }

    public String book(BookingRequest request) {
        Optional<String> error = validator.firstError(request);
        if (error.isPresent()) {
            return error.get();
        }
        Pricing pricing = pricer.price(request);
        notifier.bookingConfirmed(request, pricing);
        return "OK " + pricing.total();
    }
}
