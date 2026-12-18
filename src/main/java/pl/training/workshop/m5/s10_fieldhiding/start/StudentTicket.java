package pl.training.workshop.m5.s10_fieldhiding.start;

/**
 * Stan wyjściowy sceny s10: bilet studencki.
 *
 * Pułapka: deklaracje o tych samych nazwach co w {@link Ticket} ukrywają (przesłaniają) pole i metodę
 * statyczną bazy. Obiekt ma teraz dwa niezależne pola {@code type}; które zobaczysz, zależy od typu
 * referencji. {@code label()} z bazy widzi wartości bazy, więc zwraca {@code "BILET: NORMAL"}.
 */
public class StudentTicket extends Ticket {
    // pułapka: drugie pole "type" w tym samym obiekcie, a nie nowa wartość pierwszego
    public String type = "STUDENT";

    // pułapka: metoda statyczna ukrywa Ticket.category(), nie nadpisuje jej
    public static String category() {
        return "BILET ULGOWY";
    }
}
