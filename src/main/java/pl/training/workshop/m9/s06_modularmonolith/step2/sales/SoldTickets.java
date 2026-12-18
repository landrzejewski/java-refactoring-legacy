package pl.training.workshop.m9.s06_modularmonolith.step2.sales;

/**
 * Krok 2, model opublikowany sprzedaży: opłacona albo wykorzystana rezerwacja, widziana oczami raportów.
 * Raport nie musi wiedzieć, że „sprzedane” to statusy 1 i 2.
 */
public record SoldTickets(String screeningId, int tickets, double ticketsSum, double total) {
}
