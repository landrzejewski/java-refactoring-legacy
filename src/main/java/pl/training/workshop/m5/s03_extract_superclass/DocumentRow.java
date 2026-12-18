package pl.training.workshop.m5.s03_extract_superclass;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Kontrakt sceny: wiersz importu z systemu sprzedaży. {@code correction == true} oznacza notę korygującą. */
public record DocumentRow(boolean correction, String number, LocalDate issueDate, BigDecimal net) {
}
