package pl.training.workshop.m5.s07_collapsehierarchy.step1;

/**
 * Krok 1 sceny s07: usunięte override'y, które tylko wołały {@code super}.
 *
 * IntelliJ oznacza takie metody inspekcją "Method is identical to its super method". Zachowanie bez zmian,
 * bo i tak wykonywał się kod z {@link Hall}. Zostaje sam konstruktor z regułą VIP. To nie jest kontrakt
 * ani punkt rozszerzenia, tylko reguła tworzenia, więc w kroku 2 przeniesiemy ją do fabryki.
 */
public class ImaxHall extends Hall {
    public ImaxHall(String name, int rows, int seatsPerRow) {
        super(name, rows, seatsPerRow, rows - 1);
    }
}
