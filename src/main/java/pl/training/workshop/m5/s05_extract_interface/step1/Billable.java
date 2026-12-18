package pl.training.workshop.m5.s05_extract_interface.step1;

import java.math.BigDecimal;

import pl.training.workshop.m5.s05_extract_interface.VatRate;

/**
 * Krok 1: interfejs roli (role interface) - pozycja na rachunku. Zawiera tylko operacje, których potrzebuje
 * faktura, a nie wszystkie metody {@code Product} (zasada segregacji interfejsów, punkt 3.2).
 *
 * <p>Kontrakt (sprawdzany testami, bo {@code implements} gwarantuje tylko sygnatury): {@code name()} nie jest
 * puste, {@code netAmount()} jest nieujemne i ma dwa miejsca po przecinku, {@code vatRate()} nie jest null.
 */
public interface Billable {
    String name();

    BigDecimal netAmount();

    VatRate vatRate();
}
