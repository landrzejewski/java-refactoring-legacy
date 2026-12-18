package pl.training.workshop.m9.s02_tableownership.step2.sales;

/**
 * Krok 2, model opublikowany sprzedaży: tyle o opłaconej rezerwacji wolno wiedzieć innym modułom.
 * Kształt danych obiecuje właściciel, a nie ten, kto czyta.
 */
public record PaidBooking(String bookingId, int amount) {
}
