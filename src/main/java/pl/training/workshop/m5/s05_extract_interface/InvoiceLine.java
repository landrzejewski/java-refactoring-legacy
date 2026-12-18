package pl.training.workshop.m5.s05_extract_interface;

import java.math.BigDecimal;

/** Pozycja faktury: nazwa, netto, stawka i brutto zaokrąglone do grosza (połówki w górę). */
public record InvoiceLine(String name, BigDecimal net, VatRate vatRate, BigDecimal gross) {
}
