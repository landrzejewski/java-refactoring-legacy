package pl.training.workshop.m5.s10_fieldhiding.step2;

/**
 * Krok 2 sceny s10 (rozwiązanie): {@code category()} jako metoda instancji.
 *
 * Co się zmieniło: usunięte słowo {@code static}. Wywołanie {@code category()} w {@code label()} wybiera
 * teraz wersję według klasy obiektu, więc {@code label()} daje ten sam wynik bez względu na typ referencji.
 * Zmiana zachowania (zamierzona): student dostaje {@code "BILET ULGOWY: STUDENT"}.
 */
public class Ticket {
    private final String type;

    public Ticket() {
        this("NORMAL");
    }

    protected Ticket(String type) {
        this.type = type;
    }

    public String type() {
        return type;
    }

    // zmienione w kroku 2: metoda instancji, nadpisywalna
    public String category() {
        return "BILET";
    }

    public String label() {
        return category() + ": " + type;
    }
}
