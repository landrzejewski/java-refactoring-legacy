package pl.training.workshop.m9.s06_table_ownership.step3.orders;

/** Status zamówienia w modelu opublikowanym. Kody w tabeli ({@code N}, {@code P}, {@code L}) są szczegółem modułu. */
public enum OrderStatus {
    NEW, PAID, PAID_WITH_POINTS
}
