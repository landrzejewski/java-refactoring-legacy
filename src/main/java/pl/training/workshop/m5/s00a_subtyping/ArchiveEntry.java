package pl.training.workshop.m5.s00a_subtyping;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: faktura z lat ubiegłych zaimportowana ze starego systemu. Służy tylko do raportów,
 * nie wolno jej wysyłać ani korygować. Implementuje go klasa {@code ArchivedInvoice} każdego wariantu.
 * Nie zmieniaj go.
 */
public interface ArchiveEntry {
    String number();

    int fiscalYear();

    BigDecimal total();
}
