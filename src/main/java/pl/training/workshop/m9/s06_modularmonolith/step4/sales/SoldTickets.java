package pl.training.workshop.m9.s06_modularmonolith.step4.sales;

/** Model opublikowany sprzedaży dla raportów. */
public record SoldTickets(String screeningId, int tickets, double ticketsSum, double total) {
}
