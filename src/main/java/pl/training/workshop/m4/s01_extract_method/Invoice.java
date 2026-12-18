package pl.training.workshop.m4.s01_extract_method;

import java.util.List;

/** Faktura do wydruku zestawienia. Kontrakt sceny - nie zmieniaj. Status to tekst z dawnej bazy: ISSUED, CANCELLED, VOID. */
public record Invoice(String number, String customer, String status, List<InvoiceLine> lines) {
}
