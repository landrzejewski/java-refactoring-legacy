package pl.training.workshop.m6.s06_decorator;

import java.math.BigDecimal;
import java.util.List;

/**
 * Kontrakt sceny: koszyk z pozycjami i dodatkami. Testy rozmawiają przez niego z każdym wariantem
 * (start, step1...). Nie zmieniaj go.
 */
public interface CartLines {
    void add(LineRequest request);

    /** Ceny pozycji w kolejności dodania, razem z dodatkami. */
    List<BigDecimal> prices();

    /** Opisy pozycji na fakturze, np. {@code Kubek + pakowanie + ekspres}. */
    List<String> descriptions();

    /** SKU pozycji, które stacja pakowania musi zapakować na prezent. */
    List<String> toWrap();
}
