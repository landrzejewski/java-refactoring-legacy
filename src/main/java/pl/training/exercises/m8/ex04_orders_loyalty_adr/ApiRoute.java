package pl.training.exercises.m8.ex04_orders_loyalty_adr;

/** Trasa API w migracji figowca dusiciela (scena m8/s01b): operacja, obsługa, właściciel, warunek usunięcia. */
public record ApiRoute(String operation, String handler, String owner, String removeWhen) {
}
