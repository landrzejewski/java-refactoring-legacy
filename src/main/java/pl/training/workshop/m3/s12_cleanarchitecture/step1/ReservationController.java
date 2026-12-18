package pl.training.workshop.m3.s12_cleanarchitecture.step1;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m3.s12_cleanarchitecture.Outbox;
import pl.training.workshop.m3.s12_cleanarchitecture.RowStore;

/**
 * Krok 1: kontroler tylko tłumaczy. Parametry żądania zamienia na {@link BookSeatsCommand}, wynik
 * na "201 ...", a wyjątki na kody: {@link IllegalArgumentException} na 400,
 * {@link IllegalStateException} na 503. Wycena, zapis i publikacja przeszły do {@link BookSeats}.
 * <p>Co zostaje: kontroler sam tworzy {@code new BookSeats(db, outbox)}, więc wciąż zna bazę i kanał
 * komunikatów. Składanie grafu przeniesiemy do {@code CinemaApplication} w kroku 4.
 */
public final class ReservationController {
    private final BookSeats bookSeats;

    public ReservationController(RowStore db, Outbox outbox) {
        this.bookSeats = new BookSeats(db, outbox);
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
