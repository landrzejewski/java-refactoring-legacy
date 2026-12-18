package pl.training.workshop.m5.s00b_dispatch_overloading;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: rozliczenie partii płatności z operatorem. Implementuje go klasa {@code BatchSettlement}
 * każdego wariantu (konstruktor bez parametrów - nie zmieniaj sygnatury).
 */
public interface SettlementOperations {
    PaymentInfo addCard(String id, BigDecimal amount);

    PaymentInfo addBlik(String id, BigDecimal amount);

    /** Płatność przy odbiorze (pobranie) - zwykły {@code Payment}, bez podklasy. */
    PaymentInfo addCashOnDelivery(String id, BigDecimal amount);

    /** Suma opłat za całą partię. */
    BigDecimal totalFees();

    /** Opłata za jedną płatność wyszukaną po identyfikatorze. */
    BigDecimal feeOf(String paymentId);

    /** Linia potwierdzenia: {@code "<id>: <opis opłaty> <kwota opłaty> zł"}. */
    String confirmationLine(String paymentId);
}
