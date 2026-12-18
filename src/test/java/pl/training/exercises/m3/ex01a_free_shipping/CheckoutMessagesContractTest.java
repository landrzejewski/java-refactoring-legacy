package pl.training.exercises.m3.ex01a_free_shipping;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

/** Kontrakt ćwiczenia m3/ex01a. Wspólny dla start (Twój kod) i solution. */
abstract class CheckoutMessagesContractTest {

    protected abstract CheckoutMessages checkout();

    protected abstract String variantPackage();

    /** Hook: w ilu plikach zapisano próg 200 zł (start: 2, cel: 1). */
    protected abstract int filesWithThreshold();

    private static List<BigDecimal> lines(String... prices) {
        return List.of(prices).stream().map(BigDecimal::new).toList();
    }

    @Test
    @DisplayName("poniżej progu: dostawa 14.99 i informacja, ile brakuje")
    void belowThreshold() {
        List<BigDecimal> cart = lines("120.00", "29.99");
        assertEquals(new BigDecimal("14.99"), checkout().shippingCost(cart));
        assertEquals("Do darmowej dostawy brakuje 50.01 zł. Dostawa: 14.99 zł.", checkout().confirmationNote(cart));
    }

    @Test
    @DisplayName("powyżej progu: dostawa gratis w koszyku i w e-mailu")
    void aboveThreshold() {
        List<BigDecimal> cart = lines("150.00", "99.00");
        assertEquals(new BigDecimal("0.00"), checkout().shippingCost(cart));
        assertEquals("Dostawa gratis.", checkout().confirmationNote(cart));
    }

    /**
     * Pułapka: granica zapisana dwiema postaciami ({@code >= 0} i {@code signum() > 0}). Przy łączeniu kopii
     * łatwo zamienić „co najmniej 200” na „powyżej 200”. Wtedy koszyk za 200.00 zł płaci za dostawę.
     */
    @Test
    @DisplayName("dokładnie 200.00 zł: darmowa dostawa w obu miejscach")
    void exactlyThresholdIsFree() {
        List<BigDecimal> cart = lines("100.00", "100.00");
        assertEquals(new BigDecimal("0.00"), checkout().shippingCost(cart));
        assertEquals("Dostawa gratis.", checkout().confirmationNote(cart));
    }

    @Test
    @DisplayName("199.99 zł: brakuje 0.01 zł, a koszyk liczy opłatę")
    void oneCentBelowThreshold() {
        List<BigDecimal> cart = lines("199.99");
        assertEquals(new BigDecimal("14.99"), checkout().shippingCost(cart));
        assertEquals("Do darmowej dostawy brakuje 0.01 zł. Dostawa: 14.99 zł.", checkout().confirmationNote(cart));
    }

    @Test
    @DisplayName("pusty koszyk: brakuje 200.00 zł")
    void emptyCart() {
        assertEquals("Do darmowej dostawy brakuje 200.00 zł. Dostawa: 14.99 zł.", checkout().confirmationNote(List.of()));
    }

    @Test
    @DisplayName("miara: liczba plików z progiem 200 zł")
    void filesThatKnowTheThreshold() {
        Pattern threshold = Pattern.compile("\"200(\\.00)?\"");
        long files = Sources.javaFiles(variantPackage()).stream().map(Sources::read)
                .filter(text -> threshold.matcher(text).find()).count();
        assertEquals(filesWithThreshold(), files);
    }
}
