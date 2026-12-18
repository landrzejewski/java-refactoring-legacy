package pl.training.workshop.m5.s11_constructorcall.step2;

/**
 * Krok 2 sceny s11 (rozwiązanie): konstruktor tylko przypisuje pola.
 *
 * Co się zmieniło: pole {@code label} usunięte (Replace Field with Query, w IntelliJ Inline na polu).
 * {@code label()} woła {@code describe()} na żądanie, gdy obiekt jest już w pełni zbudowany.
 * Poprawność nie zależy od kolejności inicjalizacji i ostrzeżenie {@code this-escape} znika.
 *
 * Koszt: etykieta liczona przy każdym wywołaniu zamiast raz. Inne poprawne naprawy to przekazanie
 * wartości parametrem konstruktora albo fabryka, która woła metodę po {@code new}.
 */
public class Ticket {
    private final String seat;

    public Ticket(String seat) {
        this.seat = seat;
    }

    protected String describe() {
        return "Miejsce " + seat;
    }

    public final String label() {
        // zmienione w kroku 2: liczone na żądanie, po zakończeniu konstrukcji
        return describe();
    }
}
