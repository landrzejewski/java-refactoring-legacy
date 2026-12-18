package pl.training.workshop.m1.s03_debt_register;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Ograniczenie długu (slajd 1.3, „Strategie postępowania z długiem”): zanim kopie reguły zostaną połączone,
 * test pilnuje, że wszystkie trzy dają ten sam rabat na tabeli wejść. Ten sam test przechodzi po każdym kroku
 * spłaty, więc dowodzi, że łączenie kopii nie zmieniło zachowania.
 */
abstract class LoyaltyCopiesContractTest {
    private static final Pattern BANNER_AMOUNT = Pattern.compile("oszczędzasz (\\S+) zł");
    private static final Pattern INVOICE_AMOUNT = Pattern.compile("-(\\S+) zł");

    protected abstract CartSummaryView cart();

    protected abstract CheckoutCalculation checkout();

    protected abstract InvoiceLines invoice();

    private static String amount(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? matcher.group(1) : "0.00";
    }

    /**
     * Tabela wejść: granica 9/10, zaokrąglenie HALF_UP (12.30 x 5% = 0.615 -&gt; 0.62), grosze (0.10 -&gt; 0.01).
     * Łapie zmianę jednej kopii bez pozostałych i „równoważny” zapis, który inaczej zaokrągla.
     */
    @ParameterizedTest(name = "towary {0}, zamówień {1} -> rabat {2}")
    @CsvSource({
            "178.98, 9, 0.00",
            "178.98, 10, 8.95",
            "12.30, 10, 0.62",
            "0.10, 10, 0.01",
            "1000.00, 25, 50.00",
            "100.00, 0, 0.00"})
    @DisplayName("wszystkie trzy kopie reguły dają ten sam rabat")
    void allCopiesAgree(String goods, int paidOrders, String expectedDiscount) {
        BigDecimal value = new BigDecimal(goods);
        assertAll(
                () -> assertEquals(expectedDiscount, amount(BANNER_AMOUNT, cart().banner(value, paidOrders)), "koszyk"),
                () -> assertEquals(expectedDiscount,
                        value.subtract(checkout().amountToPay(value, paidOrders)).toPlainString(), "kasa"),
                () -> assertEquals(expectedDiscount,
                        amount(INVOICE_AMOUNT, invoice().discountLine(value, paidOrders)), "faktura"));
    }

    /** Liczba w banerze to druga postać tej samej wiedzy (próg 10). Błąd gramatyczny też jest zachowaniem. */
    @Test
    @DisplayName("baner podaje brakujące zamówienia: „Jeszcze 3 zamówień...” (z błędem, jak w start)")
    void bannerCountsMissingOrders() {
        assertEquals("Jeszcze 3 zamówień do rabatu stałego klienta", cart().banner(new BigDecimal("50.00"), 7));
    }

    @Test
    @DisplayName("baner stałego klienta podaje kwotę oszczędności")
    void bannerShowsSavings() {
        assertEquals("Jako stały klient oszczędzasz 8.95 zł", cart().banner(new BigDecimal("178.98"), 10));
    }

    @Test
    @DisplayName("faktura bez rabatu nie ma linii rabatu")
    void invoiceWithoutDiscountHasNoLine() {
        assertEquals("", invoice().discountLine(new BigDecimal("178.98"), 9));
    }

    @Test
    @DisplayName("faktura z rabatem: dokładny tekst linii")
    void invoiceDiscountLine() {
        assertEquals("Rabat lojalnościowy 5%: -8.95 zł", invoice().discountLine(new BigDecimal("178.98"), 10));
    }

    @Test
    @DisplayName("kasa bez rabatu zwraca kwotę towarów bez zmiany")
    void checkoutWithoutDiscount() {
        assertEquals("178.98", checkout().amountToPay(new BigDecimal("178.98"), 9).toPlainString());
    }
}
