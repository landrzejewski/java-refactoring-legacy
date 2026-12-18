package pl.training.workshop.m6.s05_factory;

/**
 * Kontrakt sceny: wystawianie faktur dla zamówień. Testy rozmawiają przez niego z każdym wariantem
 * (start, step1...). Nie zmieniaj go.
 */
public interface Invoicing {
    /** Realizuje zamówienie i wystawia fakturę z kolejnym numerem. */
    InvoiceDocument complete(Order order);

    /** Faktura pro forma: dokument do przedpłaty, bez numeru z numeracji faktur. */
    InvoiceDocument proforma(Order order);
}
