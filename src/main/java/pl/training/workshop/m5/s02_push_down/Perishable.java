package pl.training.workshop.m5.s02_push_down;

import java.time.LocalDate;

/**
 * Kontrakt sceny: produkt z datą przydatności. W start implementuje go {@code Product}, po przeniesieniu w dół
 * tylko {@code FoodProduct}. Nie zmieniaj go.
 */
public interface Perishable {
    LocalDate expiryDate();

    /** Produkt jest przeterminowany dopiero DZIEŃ PO dacie przydatności. */
    boolean isExpired(LocalDate today);
}
