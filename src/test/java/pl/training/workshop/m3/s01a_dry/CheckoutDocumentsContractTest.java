package pl.training.workshop.m3.s01a_dry;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import pl.training.support.Sources;

/**
 * Kontrakt sceny m3/s01a: reguła stałego klienta działa tak samo w potwierdzeniu i na fakturze. Ten sam
 * zestaw testów przechodzi dla start i każdego kroku.
 */
abstract class CheckoutDocumentsContractTest {

    protected abstract CheckoutDocuments shop();

    protected abstract String variantPackage();

    /** Hook: ile plików wariantu zawiera regułę stałego klienta (próg albo stawkę). */
    protected abstract int filesWithLoyaltyRule();

    @Test
    @DisplayName("klient z 10 zamówieniami ma 5% rabatu w potwierdzeniu")
    void regularCustomerGetsDiscount() {
        assertEquals(new BigDecimal("190.00"), shop().confirmationTotal("Anna Nowak", 10, new BigDecimal("200.00")));
    }

    @Test
    @DisplayName("klient z 9 zamówieniami płaci pełną kwotę")
    void nineOrdersIsNotRegular() {
        assertEquals(new BigDecimal("200.00"), shop().confirmationTotal("Jan Kowalski", 9, new BigDecimal("200.00")));
    }

    @Test
    @DisplayName("faktura stałego klienta: nabywca, wartość, rabat, do zapłaty")
    void invoiceForRegularCustomer() {
        assertEquals("""
                Faktura dla: Anna Nowak (stały klient)
                Wartość: 200.00
                Rabat: 10.00
                Do zapłaty: 190.00""", shop().invoice("Anna Nowak", 10, new BigDecimal("200.00")));
    }

    /**
     * Pułapka DRY: dwie kopie reguły rozjeżdżają się po cichu. Test łapie każdą podmianę kopii, która zmienia
     * próg ({@code > 10} zamiast {@code >= 10}), stawkę albo kolejność zaokrąglenia. 10.10 zł to kwota, przy
     * której zaokrąglenie rabatu przed odjęciem (0.51) daje 9.59 zamiast 9.60.
     */
    @ParameterizedTest(name = "{1} zamówień, koszyk {2}: do zapłaty {0}")
    @CsvSource({
            "200.00, 9, 200.00",
            "190.00, 10, 200.00",
            "10.10, 9, 10.10",
            "9.60, 10, 10.10",
            "94.99, 25, 99.99"})
    @DisplayName("kwota na fakturze = kwota w potwierdzeniu")
    void invoiceAmountEqualsConfirmation(String expected, int ordersCount, String cart) {
        BigDecimal total = new BigDecimal(cart);
        String invoice = shop().invoice("Ewa Lis", ordersCount, total);
        BigDecimal confirmation = shop().confirmationTotal("Ewa Lis", ordersCount, total);
        assertEquals(new BigDecimal(expected), confirmation);
        assertEquals("Do zapłaty: " + confirmation, invoice.lines().toList().getLast());
    }

    @Test
    @DisplayName("oznaczenie stałego klienta na fakturze od 10 zamówień, nie od 11")
    void regularMarkFollowsSameThreshold() {
        assertEquals("Faktura dla: Jan Kowalski", shop().invoice("Jan Kowalski", 9, BigDecimal.TEN).lines().findFirst().orElseThrow());
        assertEquals("Faktura dla: Anna Nowak (stały klient)", shop().invoice("Anna Nowak", 10, BigDecimal.TEN).lines().findFirst().orElseThrow());
    }

    /** Miara: w ilu plikach trzeba szukać reguły przy zmianie progu albo stawki (start 3 -> step3 1). */
    @Test
    @DisplayName("miara: liczba plików z regułą stałego klienta")
    void filesThatKnowTheRule() {
        Pattern rule = Pattern.compile("ordersCount\\(?\\)?\\s*>|0\\.95|0\\.05");
        long files = Sources.javaFiles(variantPackage()).stream().map(Sources::read)
                .filter(text -> rule.matcher(text).find()).count();
        assertEquals(filesWithLoyaltyRule(), files);
    }
}
