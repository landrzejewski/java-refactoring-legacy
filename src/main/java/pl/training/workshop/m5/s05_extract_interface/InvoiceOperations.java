package pl.training.workshop.m5.s05_extract_interface;

import java.math.BigDecimal;
import java.util.List;

/**
 * Kontrakt sceny: faktura widziana przez testy. Implementuje go klasa {@code Invoice} każdego wariantu
 * (konstruktor {@code Invoice(String number)} - nie zmieniaj go).
 */
public interface InvoiceOperations {
    List<InvoiceLine> lines();

    BigDecimal totalNet();

    BigDecimal totalGross();
}
