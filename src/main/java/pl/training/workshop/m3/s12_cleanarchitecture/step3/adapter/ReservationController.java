package pl.training.workshop.m3.s12_cleanarchitecture.step3.adapter;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m3.s12_cleanarchitecture.Outbox;
import pl.training.workshop.m3.s12_cleanarchitecture.RowStore;
import pl.training.workshop.m3.s12_cleanarchitecture.step3.app.BookSeats;
import pl.training.workshop.m3.s12_cleanarchitecture.step3.app.BookSeatsCommand;
import pl.training.workshop.m3.s12_cleanarchitecture.step3.app.Booking;

/**
 * Adapter wejściowy: tłumaczy parametry żądania na {@link BookSeatsCommand}, wynik na "201 ...", a
 * wyjątki na kody odpowiedzi (400 dla błędnych danych, 503 dla niedostępnej bazy).
 * <p>W krokach 2 i 3 sam składa też graf obiektów: tworzy adaptery wyjściowe i przypadek użycia. Przez
 * to wciąż zna {@code RowStore} i {@code Outbox}. Przeniesiemy to do composition root w kroku 4.
 */
public final class ReservationController {
    private final BookSeats bookSeats;

    public ReservationController(RowStore db, Outbox outbox) {
        this.bookSeats = new BookSeats(
                new RowStoreReservationStore(db), new OutboxBookingNotifier(outbox));
    }

    public String handle(Map<String, String> params) {
        String email = params.get("email");
        if (email == null || email.isBlank()) {
            return "400 brak email";
        }
        List<Integer> rows = Arrays.stream(params.getOrDefault("rows", "").split(","))
                .filter(s -> !s.isBlank()).map(Integer::parseInt).toList();
        try {
            Booking booking = bookSeats.execute(
                    new BookSeatsCommand(email, params.getOrDefault("format", "2D"), rows));
            return "201 " + booking.id() + " " + booking.total();
        } catch (IllegalArgumentException e) { // błąd danych od klienta
            return "400 " + e.getMessage();
        } catch (IllegalStateException e) { // świat zewnętrzny niedostępny
            return "503 " + e.getMessage();
        }
    }
}
