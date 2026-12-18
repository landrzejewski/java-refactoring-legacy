package pl.training.workshop.m5.s10_fieldhiding.step1;

/**
 * Krok 1 sceny s10: ukrywające pole usunięte, wartość idzie do bazy przez {@code super("STUDENT")}.
 *
 * Ukrywająca metoda statyczna {@code category()} jeszcze zostaje.
 */
public class StudentTicket extends Ticket {
    public StudentTicket() {
        super("STUDENT");
    }

    // pułapka static jeszcze zostaje (krok 2)
    public static String category() {
        return "BILET ULGOWY";
    }
}
