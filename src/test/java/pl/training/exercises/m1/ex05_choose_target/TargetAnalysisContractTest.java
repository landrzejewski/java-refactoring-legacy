package pl.training.exercises.m1.ex05_choose_target;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Kontrakt ćwiczenia. Każdy test jest pomijany, dopóki odpowiadająca mu metoda zwraca „nie policzone”
 * (-1, pusta lista, {@code null}). Gotowe = zero pominiętych.
 */
abstract class TargetAnalysisContractTest {
    private static final String P = "src/main/java/pl/shop/";
    static final String BACK_OFFICE = P + "backoffice/ShopBackOffice.java";
    static final String PRICE_LIST = P + "pricing/PriceList.java";
    static final String TAX_REPORT = P + "tax/LegacyTaxReport.java";

    /** Złożoność z narzędzia. LegacyTaxReport jest najbardziej złożony i od roku nikt go nie zmienił. */
    static final Map<String, Integer> COMPLEXITY = Map.of(
            BACK_OFFICE, 60, PRICE_LIST, 3, TAX_REPORT, 90, P + "newsletter/NewsletterTemplate.java", 2);

    protected abstract TargetAnalysis analysis();

    static String backOfficeLog() {
        try (InputStream in = TargetAnalysisContractTest.class.getResourceAsStream("/m1/git-log-backoffice.txt")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Test
    @DisplayName("LCOM klasy ShopBackOffice = 27 (36 par rozłącznych - 9 par ze wspólnym polem)")
    void lcomOfBackOffice() {
        assumeTrue(analysis().lcom() >= 0, "policz lcom()");
        assertEquals(27, analysis().lcom());
    }

    /** LCOM nie mówi, ile jest odpowiedzialności ani które to są - grupy metod mówią. */
    @Test
    @DisplayName("trzy grupy metod: katalog i ceny, klienci i lojalność z newsletterem, raport")
    void threeMethodClusters() {
        assumeFalse(analysis().methodClusters().isEmpty(), "znajdź grupy metod");
        assertEquals(Set.of(
                Set.of("addProduct", "changePrice", "reserveStock", "price"),
                Set.of("registerCustomer", "addPoints", "redeemPoints", "subscribe", "sendNewsletter"),
                Set.of("dailyReport")), new HashSet<>(analysis().methodClusters()));
    }

    @Test
    @DisplayName("cel refaktoryzacji: ShopBackOffice (14 zmian x 60)")
    void targetIsComplexAndChanged() {
        String target = analysis().refactoringTarget(backOfficeLog(), COMPLEXITY);
        assumeTrue(target != null, "wybierz cel z rankingu punktów zapalnych");
        assertEquals(BACK_OFFICE, target);
    }

    /** Łapie wybór według samej liczby zmian albo samej złożoności. */
    @Test
    @DisplayName("ani najczęściej zmieniany PriceList, ani najbardziej złożony LegacyTaxReport")
    void targetIsNeitherOnlyFrequentNorOnlyComplex() {
        String target = analysis().refactoringTarget(backOfficeLog(), COMPLEXITY);
        assumeTrue(target != null, "wybierz cel z rankingu punktów zapalnych");
        assertNotEquals(PRICE_LIST, target);
        assertNotEquals(TAX_REPORT, target);
    }
}
