package pl.training.workshop.m5.s03_extract_superclass;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * Kontrakt sceny: rejestr sprzedaży VAT. Implementuje go klasa {@code VatRegister} każdego wariantu
 * (konstruktor bezparametrowy - nie zmieniaj go).
 */
public interface VatRegisterOperations {
    /** Tworzy dokument z wiersza importu i dopisuje go do rejestru. */
    void record(DocumentRow row);

    /** Netto miesiąca: faktury na plus, noty korygujące na minus. */
    BigDecimal monthlyNet(YearMonth month);
}
