package pl.training.workshop.m6.s05_factory;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Faktura widziana z zewnątrz. Klasa faktury jest w pakiecie wariantu i ją implementuje. */
public interface InvoiceDocument {
    String number();

    LocalDate issued();

    LocalDate due();

    BigDecimal taxRate();

    boolean proforma();

    boolean paid();

    /** Wartość brutto: netto plus podatek, zaokrąglona do grosza. */
    BigDecimal gross();
}
