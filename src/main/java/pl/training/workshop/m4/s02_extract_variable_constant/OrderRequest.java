package pl.training.workshop.m4.s02_extract_variable_constant;

import java.math.BigDecimal;

/** Zapytanie o wycenę hurtową: liczba sztuk, cena jednostkowa, kraj dostawy. Kontrakt sceny - nie zmieniaj. */
public record OrderRequest(int quantity, BigDecimal itemPrice, String country) {
}
