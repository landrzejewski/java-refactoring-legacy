package pl.training.workshop.m9.s02_tableownership.step3.sales;

/** Opublikowany odczyt sprzedaży: tyle o opłaconej rezerwacji wolno wiedzieć innym modułom. */
public record PaidBooking(String bookingId, int amount) {
}
