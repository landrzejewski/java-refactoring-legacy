package pl.training.workshop.m8.s05_boyscout.step2;

import java.util.Locale;

import pl.training.workshop.m8.s05_boyscout.Ticket;

/**
 * Krok 2: poprawna, mała poprawa Boy Scout - tylko w dotykanej metodzie i bez zmiany kontraktu.
 * Wychodzi ze start, a nie z antyprzykładu z kroku 1.
 * <p>
 * Ruchy: Rename (⇧F6) parametru {@code t} na {@code ticket}, StringBuilder zamiast konkatenacji,
 * {@code String.join} zamiast ręcznej pętli (metoda biblioteczna o identycznym działaniu),
 * Extract Method {@link #phoneLine(Ticket)} dla linii telefonu. Co bez zmian: każdy znak wydruku.
 * <p>
 * Sortowanie miejsc, wielkość liter i format kwoty zostają - to decyzje biznesowe na osobny commit.
 * Nowa linia "Sala" też trafi do osobnego commita, po tym sprzątaniu (scena s06).
 */
public final class TicketPrinter {
    public String print(Ticket ticket) {
        return new StringBuilder()
                .append("Film: ").append(ticket.title()).append('\n')
                .append("Seans: ").append(ticket.start().toLocalDate()).append(' ')
                .append(ticket.start().toLocalTime()).append('\n')
                .append("Miejsca: ").append(String.join(", ", ticket.seats())).append('\n')
                .append("Klient: ").append(ticket.email().trim()).append('\n')
                .append(phoneLine(ticket)).append('\n')
                .append("Do zaplaty: ").append(String.format(Locale.ROOT, "%.2f", ticket.total()))
                .append('\n')
                .toString();
    }

    private static String phoneLine(Ticket ticket) {
        return "Tel: " + (ticket.phone() != null ? ticket.phone() : "-"); // "-" jak w start, linia zostaje
    }
}
