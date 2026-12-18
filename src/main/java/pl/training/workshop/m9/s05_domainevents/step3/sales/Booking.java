package pl.training.workshop.m9.s05_domainevents.step3.sales;

/** Rezerwacja sprzedaży. Bez zmian. */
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
