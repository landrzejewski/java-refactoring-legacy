package pl.training.exercises.m5.ex04_business_customer;

import java.math.BigDecimal;

/** Kontrakt ćwiczenia: klient widziany przez testy. Implementuje go klasa {@code Customer} (i jej podklasy). Nie zmieniaj go. */
public interface CustomerInfo {
    /** Nagłówek dokumentu sprzedaży: sama nazwa albo nazwa z NIP-em. */
    String invoiceHeader();

    /** Termin płatności w dniach: firma 30, osoba prywatna 0; status VIP dodaje 14 dni. */
    int paymentTermDays();

    /** Zakup na kredyt kupiecki: tylko firma i tylko do wysokości limitu (włącznie). */
    boolean canBuyOnCredit(BigDecimal amount);

    boolean isVip();

    /** Program lojalnościowy nadaje status VIP w trakcie życia klienta. */
    void promoteToVip();
}
