package pl.training.workshop.m3.s00_design_cost;

import java.math.BigDecimal;

/** Pozycja koszyka: cena jednostkowa netto i liczba sztuk. Kontrakt sceny - nie zmieniaj. */
public record Line(String name, Category category, BigDecimal netPrice, int quantity) {

    public BigDecimal net() {
        return netPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
