package pl.training.workshop.m5.s00a_subtyping;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: to, co testy wiedzą o fakturze sprzedaży. Implementuje go klasa {@code Invoice} każdego
 * wariantu, a więc także każdy jej podtyp. Nie zmieniaj go.
 *
 * <p>Kontrakt faktury (sprawdzany testem kontraktowym dla każdego podtypu):
 * <ul>
 *   <li>{@code total()} to suma pozycji i korekt;</li>
 *   <li>{@code correct(kwota)} dodaje korektę i zmienia {@code total()} dokładnie o tę kwotę;</li>
 *   <li>niewysłaną fakturę można wysłać raz ({@code InvoiceSender.send}), potem {@code isSent()} zwraca true.</li>
 * </ul>
 */
public interface InvoiceOperations {
    String number();

    BigDecimal total();

    boolean isSent();

    void correct(BigDecimal amount);
}
