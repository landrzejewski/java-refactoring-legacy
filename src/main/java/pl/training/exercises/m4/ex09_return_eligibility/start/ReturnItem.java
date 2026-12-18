package pl.training.exercises.m4.ex09_return_eligibility.start;

import java.time.LocalDateTime;

/**
 * Pozycja do zwrotu. {@code deliveredAt} jest {@code null}, dopóki kurier nie doręczy paczki.
 * Tu pracujesz. Nie zmieniaj konstruktora - używają go testy.
 */
public class ReturnItem {
    private final String sku;
    private final LocalDateTime deliveredAt;
    private final boolean hygieneOpened;

    public ReturnItem(String sku, LocalDateTime deliveredAt, boolean hygieneOpened) {
        this.sku = sku;
        this.deliveredAt = deliveredAt;
        this.hygieneOpened = hygieneOpened;
    }

    public String sku() {
        return sku;
    }

    public LocalDateTime deliveredAt() {
        return deliveredAt;
    }

    /** Produkt higieniczny (np. szczoteczka) z otwartym opakowaniem - nie podlega zwrotowi. */
    public boolean isHygieneOpened() {
        return hygieneOpened;
    }
}
