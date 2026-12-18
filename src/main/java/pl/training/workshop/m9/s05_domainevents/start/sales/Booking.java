package pl.training.workshop.m9.s05_domainevents.start.sales;

/** Rezerwacja sprzedaży. Status zmienia się z NEW na PAID dopiero na końcu płatności. */
final class Booking {
    final String id;
    final String email;
    final int amount;
    String status = "NEW";

    Booking(String id, String email, int amount) {
        this.id = id;
        this.email = email;
        this.amount = amount;
    }
}
