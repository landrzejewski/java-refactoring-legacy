package pl.training.workshop.m5.s02_pullupfield.step3;

/**
 * Krok 3 sceny s02 (rozwiązanie): Pull Up Field dla {@code seat} i Pull Up Method dla {@code seat()}.
 *
 * Co się zmieniło: pole i akcesor są teraz tylko tutaj. Pole jest {@code private final} i ustawia je
 * konstruktor bazy, wywoływany przez {@code super(...)}. Podklasy czytają miejsce przez {@code seat()}.
 *
 * Dlaczego nie {@code protected}: pole chronione mogłaby zmienić każda podklasa, z pominięciem
 * jakiejkolwiek reguły. Zachowanie bez zmian.
 */
public abstract class Ticket {
    // przeniesione w kroku 3 z trzech podklas; jedno źródło stanu miejsca
    private final String seat;

    protected Ticket(String seat) {
        this.seat = seat;
    }

    public String seat() {
        return seat;
    }

    public abstract String describe();
}
