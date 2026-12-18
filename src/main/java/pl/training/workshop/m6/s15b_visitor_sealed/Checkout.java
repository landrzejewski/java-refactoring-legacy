package pl.training.workshop.m6.s15b_visitor_sealed;

import java.math.BigDecimal;
import java.util.List;

/**
 * Kontrakt sceny: operacje kasy, przez które testy rozmawiają z każdym wariantem.
 * Nie zmieniaj go - refaktoryzacja dzieje się w {@code ReceiptService} i klasach pozycji w pakietach wariantów.
 */
public interface Checkout {
    /** Podatek od jednej pozycji. */
    BigDecimal tax(CartLine line);

    /** Jedna linia paragonu. */
    String receiptLine(CartLine line);

    /** Cały paragon: linie w kolejności koszyka, suma brutto i suma VAT. */
    String receipt(List<CartLine> lines);
}
