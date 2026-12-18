package pl.training.exercises.m9.ex05_carrier_acl;

import java.time.LocalDate;

/**
 * Model zewnętrznego przewoźnika (dostawca, upstream) - nie zmieniaj go, to nie nasz kod.
 *
 * <p>Kody statusów przewoźnika: {@code PU} odebrana od nadawcy, {@code TRN} w transporcie, {@code OFD} wydana
 * kurierowi do doręczenia, {@code DLV} doręczona pod drzwi, {@code DLP} doręczona do paczkomatu,
 * {@code EXC} nieudana próba doręczenia, {@code RTS} zwrot do nadawcy. Przewoźnik dodaje nowe kody bez uprzedzenia.
 */
public record CarrierEvent(String parcelRef, String code, LocalDate date) {
}
