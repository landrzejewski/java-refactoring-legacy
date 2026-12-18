package pl.training.workshop.m9.s05_bounded_context.step5.accounting;

/**
 * Produkt w znaczeniu księgowości (slajd 9.5): pozycja ze stawką podatku i kontem przychodu.
 * Nazwa jest kopią nazwy z katalogu - to nie narusza DRY, bo nazwa na fakturze i w katalogu
 * zmieniają się z różnych powodów (punkt 7.4).
 */
public record InvoiceItem(String sku, String name, TaxRate taxRate, String revenueAccount) {
}
