package pl.training.workshop.m9.s05_domainevents.step2.sales;

/**
 * Zdarzenie domenowe, bez zmian względem kroku 1. Identyfikator rezerwacji służy też jako identyfikator
 * zdarzenia, bo rezerwację można opłacić tylko raz.
 */
public record TicketsPaid(String bookingId, String email, int amount) {
}
