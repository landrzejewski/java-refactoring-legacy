package pl.training.workshop.m1.s01_legacy_definition;

import java.math.BigDecimal;

/**
 * Wynik wyliczenia sum zamówienia. Wszystkie kwoty mają dwa miejsca po przecinku.
 *
 * @param goods           wartość towarów netto
 * @param loyaltyDiscount rabat stałego klienta
 * @param shipping        koszt dostawy
 * @param vat             podatek VAT
 * @param gross           kwota do zapłaty
 */
public record Totals(BigDecimal goods, BigDecimal loyaltyDiscount, BigDecimal shipping, BigDecimal vat,
                     BigDecimal gross) {
}
