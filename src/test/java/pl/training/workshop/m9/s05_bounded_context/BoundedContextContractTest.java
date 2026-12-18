package pl.training.workshop.m9.s05_bounded_context;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Ratchet;
import pl.training.support.SourceDependencies;

/**
 * Kontrakt sceny m9/s05: faktury, korekty i pro forma muszą wyglądać tak samo w każdym wariancie, a katalog
 * i magazyn działać jak dotąd. Testy architektury w {@link Boundaries} mają stan bazowy podawany przez
 * podklasę (zapadka): kolejne kroki tylko go zmniejszają.
 */
abstract class BoundedContextContractTest {
    private ShopOperations shop;

    /** Hook wariantu: nowy sklep ({@code new ShopApp()} z pakietu kroku). */
    protected abstract ShopOperations newShop();

    /** Hook wariantu: pakiet wariantu, np. {@code pl.training.workshop.m9.s05_bounded_context.step3}. */
    protected abstract String variantPackage();

    /** Stan bazowy: które pliki księgowości znają typy innych kontekstów (poza {@code shared.Money}). */
    protected Set<String> accountingForeignTypes() {
        return Set.of("CatalogTranslator uses catalog.CatalogProduct", "CatalogTranslator uses catalog.CatalogService");
    }

    /** Stan bazowy: typy wspólnego pakietu {@code shared} używane przez konteksty. */
    protected Set<String> sharedKernelTypes() {
        return Set.of("shared.Money");
    }

    /** Stan bazowy: pliki księgowości, które same zamieniają kategorię katalogu na stawkę VAT. */
    protected Set<String> categoryRuleFiles() {
        return Set.of("CatalogTranslator");
    }

    @BeforeEach
    void products() {
        shop = newShop();
        shop.addProduct("BOOK-1", "Refaktoryzacja", "books", new BigDecimal("89.00"), 600, "A-01", "700-KS");
        shop.addProduct("FOOD-1", "Kawa ziarnista", "food", new BigDecimal("49.90"), 1000, "B-02", "700-SP");
        shop.addProduct("PHONE-1", "Telefon", "electronics", new BigDecimal("1299.99"), 180, "C-03", "700-EL");
        shop.addProduct("MUG-1", "Kubek", "general", new BigDecimal("19.99"), 350, "A-02", "700-AK");
        shop.addProduct("TOY-1", "Klocki", "toys", new BigDecimal("59.00"), 900, "D-01", "700-AK");
    }

    private static OrderLine line(String sku, int quantity, String unitNet) {
        return new OrderLine(sku, quantity, new BigDecimal(unitNet));
    }

    private BigDecimal rateOf(String sku) {
        return shop.invoice(List.of(line(sku, 1, "10.00"))).lines().getFirst().taxRate();
    }

    @Nested
    @DisplayName("stawka VAT według kategorii katalogu")
    class TaxRates {
        @Test
        @DisplayName("książki: 5%")
        void booksAreReduced5() {
            assertEquals(new BigDecimal("0.05"), rateOf("BOOK-1"));
        }

        @Test
        @DisplayName("żywność: 8%")
        void foodIsReduced8() {
            assertEquals(new BigDecimal("0.08"), rateOf("FOOD-1"));
        }

        @Test
        @DisplayName("elektronika i towary ogólne: 23%")
        void otherCategoriesAreStandard() {
            assertEquals(new BigDecimal("0.23"), rateOf("PHONE-1"));
            assertEquals(new BigDecimal("0.23"), rateOf("MUG-1"));
        }

        /**
         * Pułapka: katalog dodaje kategorie bez pytania księgowości. Tłumacz zrobiony przez
         * {@code TaxRate.valueOf(category.toUpperCase())} albo {@code switch} bez gałęzi domyślnej rzuci wyjątek.
         */
        @Test
        @DisplayName("nieznana księgowości kategoria (toys) dostaje stawkę podstawową, a nie wyjątek")
        void unknownCategoryUsesStandardRate() {
            assertEquals(new BigDecimal("0.23"), rateOf("TOY-1"));
        }

        @Test
        @DisplayName("korekta i pro forma stosują tę samą stawkę co faktura")
        void correctionAndProformaUseSameRate() {
            assertEquals(new BigDecimal("0.05"),
                    shop.correction(List.of(line("BOOK-1", 1, "10.00"))).lines().getFirst().taxRate());
            assertEquals(new BigDecimal("10.80"), shop.proformaGross(List.of(line("FOOD-1", 1, "10.00"))));
            assertEquals(new BigDecimal("12.30"), shop.proformaGross(List.of(line("TOY-1", 1, "10.00"))));
        }
    }

    @Nested
    @DisplayName("faktura, korekta i pro forma")
    class Documents {
        @Test
        @DisplayName("pozycja faktury ma nazwę z katalogu, konto przychodu księgowości i kwoty z ceny zapłaconej")
        void invoiceLineCombinesCatalogAndAccountingData() {
            InvoiceView invoice = shop.invoice(List.of(line("BOOK-1", 2, "80.00")));

            assertEquals(List.of(new InvoiceLine("BOOK-1", "Refaktoryzacja", new BigDecimal("0.05"), 2,
                    new BigDecimal("160.00"), new BigDecimal("8.00"), "700-KS")), invoice.lines());
            assertEquals("FAKTURA", invoice.kind());
            assertEquals(new BigDecimal("168.00"), invoice.gross());
        }

        /** Pułapka: „uproszczenie” do sumy netto razy stawka da 0,05 zamiast 0,04. */
        @Test
        @DisplayName("VAT jest zaokrąglany w każdej pozycji osobno")
        void vatIsRoundedPerLine() {
            InvoiceView invoice = shop.invoice(List.of(line("MUG-1", 1, "0.10"), line("PHONE-1", 1, "0.10")));
            assertEquals(new BigDecimal("0.04"), invoice.vat());
        }

        @Test
        @DisplayName("korekta ma kwoty ujemne")
        void correctionIsNegative() {
            InvoiceView correction = shop.correction(List.of(line("BOOK-1", 1, "80.00")));

            assertEquals("KOREKTA", correction.kind());
            assertEquals(new BigDecimal("-80.00"), correction.net());
            assertEquals(new BigDecimal("-4.00"), correction.vat());
            assertEquals("700-KS", correction.lines().getFirst().revenueAccount());
        }

        @Test
        @DisplayName("pro forma sumuje brutto pozycji")
        void proformaSumsGross() {
            assertEquals(new BigDecimal("211.20"),
                    shop.proformaGross(List.of(line("BOOK-1", 2, "80.00"), line("FOOD-1", 1, "40.00"))));
        }

        @Test
        @DisplayName("nieznany produkt: IllegalArgumentException z numerem SKU")
        void unknownProductIsRejected() {
            var error = assertThrows(IllegalArgumentException.class,
                    () -> shop.invoice(List.of(line("NOPE", 1, "1.00"))));
            assertEquals("unknown product NOPE", error.getMessage());
        }
    }

    @Nested
    @DisplayName("katalog i magazyn działają jak dotąd")
    class OtherContexts {
        @Test
        @DisplayName("karta produktu pokazuje nazwę i cenę katalogową")
        void productPage() {
            assertEquals("Kubek - 19.99 zł", shop.productPage("MUG-1"));
        }

        @Test
        @DisplayName("etykieta kompletacji pokazuje lokalizację i wagę")
        void pickingLabel() {
            assertEquals("MUG-1 @ A-02 (350 g)", shop.pickingLabel("MUG-1"));
        }
    }

    @Nested
    @DisplayName("granice kontekstów (zapadka)")
    class Boundaries {
        @Test
        @DisplayName("typy innych kontekstów zna w księgowości tylko tłumacz (warstwa antykorupcyjna)")
        void onlyTranslatorKnowsCatalogModel() {
            Ratchet.check(ContextReferences.foreignTypesByFile(variantPackage(), "accounting", Set.of("shared.Money")),
                    accountingForeignTypes());
        }

        @Test
        @DisplayName("regułę „kategoria na stawkę” zawiera jeden plik księgowości")
        void categoryRuleLivesInOnePlace() {
            Ratchet.check(ContextReferences.filesContaining(variantPackage(), "accounting", Set.of("\"books\"", "\"C-10\"")),
                    categoryRuleFiles());
        }

        @Test
        @DisplayName("wspólne jądro (shared) jest małe: docelowo tylko Money")
        void sharedKernelIsSmall() {
            var used = new TreeSet<String>();
            for (String entry : SourceDependencies.ofPackage(variantPackage()).foreignTypes()) {
                String type = entry.substring(entry.indexOf(" uses ") + " uses ".length());
                if (type.startsWith("shared.")) {
                    used.add(type);
                }
            }
            Ratchet.check(used, sharedKernelTypes());
        }
    }
}
