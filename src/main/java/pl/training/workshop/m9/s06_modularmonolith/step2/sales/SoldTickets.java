package pl.training.workshop.m9.s06_modularmonolith.step2.sales;

/** Opublikowany odczyt sprzedaży: opłacona albo wykorzystana rezerwacja, widziana oczami raportów. */
public record SoldTickets(String screeningId, int tickets, double ticketsSum, double total) {
}
