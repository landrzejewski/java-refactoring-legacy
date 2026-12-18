package pl.training.workshop.m4.s04_rename.step4;

import pl.training.workshop.m4.s04_rename.JsonName;

/**
 * Konto lojalnościowe klienta. Eksportowane do CRM przez {@code JsonExport}. Nazwa pola w kodzie i klucz
 * w JSON są rozdzielone: {@code customerName} w kodzie, {@code cst_nm} w formacie danych.
 */
class LoyaltyAccount {
    @JsonName("cst_nm")
    String customerName;
    int points;

    LoyaltyAccount(String customerName) {
        this.customerName = customerName;
    }
}
