package pl.training.workshop.m3.s01a_dry;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: potwierdzenie zamówienia i faktura dla tego samego koszyka. Testy rozmawiają przez niego
 * z każdym wariantem. Nie zmieniaj.
 *
 * <p>Reguła biznesowa: stały klient (co najmniej 10 zamówień) ma 5% rabatu; kwotę zaokrągla się do grosza
 * (HALF_UP) po odjęciu rabatu.
 */
public interface CheckoutDocuments {
    /** Kwota w potwierdzeniu zamówienia. */
    BigDecimal confirmationTotal(String customerName, int ordersCount, BigDecimal cartTotal);

    /** Tekst faktury: nabywca, wartość, rabat i kwota do zapłaty. */
    String invoice(String customerName, int ordersCount, BigDecimal cartTotal);
}
