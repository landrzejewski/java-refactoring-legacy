package pl.training.workshop.m9.s08_domain_events.step4.events;

import pl.training.workshop.m9.s08_domain_events.Database;

/**
 * Skrzynka odbiorcza (inbox): identyfikatory zdarzeń już przetworzonych przez danego odbiorcę. Odbiorca
 * sprawdza ją i zapisuje w tej samej transakcji co swoją zmianę, więc ponowne dostarczenie nic nie zmienia.
 * „Dokładnie raz” to w praktyce „co najmniej raz” plus taka deduplikacja (slajd 9.8).
 */
public class Inbox {
    private final Database db;

    public Inbox(Database db) {
        this.db = db;
    }

    /** Zwraca {@code true} i zapamiętuje zdarzenie przy pierwszym dostarczeniu, {@code false} przy powtórce. */
    public boolean firstDelivery(String receiver, DomainEvent event) {
        return db.table("inbox").putIfAbsent(receiver + ":" + event.eventId(), Boolean.TRUE) == null;
    }
}
