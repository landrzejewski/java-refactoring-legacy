package pl.training.workshop.m5.s07_collapsehierarchy.start;

/**
 * Stan wyjściowy sceny s07: sala IMAX jako podklasa.
 *
 * Co jest nie tak: podklasa nie ma własnego stanu, a jej override'y tylko wołają {@code super}.
 * Jedyna różnica to reguła w konstruktorze: VIP w dwóch ostatnich rzędach. Nikt nie sprawdza
 * {@code instanceof ImaxHall}.
 *
 * Dlaczego to boli: osobny typ sugeruje osobne zachowanie, którego nie ma. Czytelnik musi otworzyć
 * dwie klasy, żeby się o tym przekonać, a każda zmiana w {@link Hall} każe sprawdzać podklasę.
 *
 * Gdzie patrzeć: co ta klasa robi inaczej niż {@link Hall}? Czy to jest kontrakt, wariant zachowania,
 * czy tylko sposób utworzenia obiektu?
 */
public class ImaxHall extends Hall {
    public ImaxHall(String name, int rows, int seatsPerRow) {
        // jedyna wiedza tej klasy: VIP od przedostatniego rzędu
        super(name, rows, seatsPerRow, rows - 1);
    }

    @Override
    // zapach: override, który niczego nie zmienia
    public int capacity() {
        return super.capacity();
    }

    @Override
    public String describe() {
        return super.describe();
    }
}
