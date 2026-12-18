package pl.training.workshop.m5.s15_compatibility.step4;

import pl.training.workshop.shared.Money;

/**
 * Krok 4 sceny s15 (rozwiązanie): stara sygnatura wraca jako przestarzałe przeciążenie delegujące.
 *
 * Stare binaria znajdują swój deskryptor {@code quote(StudentTicket)}, a nowi klienci dostają ostrzeżenie
 * o przestarzałej metodzie. Usunięcie planujemy jako osobną, zapowiedzianą zmianę łamiącą (np. w 3.0).
 *
 * Uwaga na przeciążenia (scena s09): nowy klient z argumentem typu {@code StudentTicket} wybierze
 * przestarzałą metodę, bo jest bardziej szczegółowa. Dlatego ciało tylko deleguje.
 */
public final class BoxOfficeApi {
    public Money quote(Ticket ticket) {
        return ticket.price();
    }

    /** Zgodność binarna ze skompilowanymi wtyczkami 1.x. */
    @Deprecated(since = "2.0")
    public Money quote(StudentTicket ticket) {
        // rzutowanie konieczne: bez niego kompilator wybrałby tę samą metodę i powstałaby nieskończona rekurencja
        return quote((Ticket) ticket);
    }
}
