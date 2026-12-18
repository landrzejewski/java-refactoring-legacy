package pl.training.workshop.m5.s10_fieldhiding.start;

/**
 * Stan wyjściowy sceny s10: bilet z polem {@code type} i statyczną metodą {@code category()}.
 *
 * Co jest nie tak: oba te elementy wyglądają na "nadpisywalne", ale nie są. Pola i metody {@code static}
 * wiąże kompilator według typu, w którym stoi odwołanie, a nie JVM według klasy obiektu.
 * {@code label()} jest skompilowane tutaj, więc zawsze czyta {@code Ticket.type} i woła
 * {@code Ticket.category()}, także dla obiektu {@link StudentTicket}.
 *
 * Gdzie patrzeć: ile pól {@code type} ma obiekt {@code new StudentTicket()}? Co zwraca jego {@code label()}?
 */
public class Ticket {
    // publiczne pole: podklasa może je przesłonić, a nie nadpisać
    public String type = "NORMAL";

    public static String category() {
        return "BILET";
    }

    public String label() {
        // wiązane statycznie: Ticket.category() i pole Ticket.type
        return category() + ": " + type;
    }
}
