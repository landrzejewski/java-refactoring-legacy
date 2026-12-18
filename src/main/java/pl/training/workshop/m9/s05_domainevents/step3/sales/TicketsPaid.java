package pl.training.workshop.m9.s05_domainevents.step3.sales;

/** Zdarzenie domenowe, bez zmian. Identyfikator rezerwacji służy też jako identyfikator zdarzenia. */
public record TicketsPaid(String bookingId, String email, int amount) {
}
