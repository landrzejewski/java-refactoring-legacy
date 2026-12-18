package pl.training.workshop.m6.s17_pattern_cost;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

/**
 * Reguły punktów zapisane PRZED usuwaniem wzorców. Refaktoryzacja od wzorca też jest refaktoryzacją:
 * punkty za zamówienia, zwroty i bonus poziomu muszą być identyczne w każdym wariancie.
 *
 * <p>Grupa „struktura wariantu” sprawdza, że dany krok naprawdę usunął pośrednictwo, które miał usunąć.
 */
abstract class LoyaltyContractTest {
    /** Hook wariantu: punkt wejścia danego kroku. */
    protected abstract Loyalty newLoyalty();

    /** Hook: ile kroków usuwania wzorców wykonano w wariancie (start = 0). */
    protected int stepsDone() {
        return 0;
    }

    private static BigDecimal pln(String amount) {
        return new BigDecimal(amount);
    }

    @Nested
    @DisplayName("punkty za zamówienie")
    class Orders {
        @Test
        @DisplayName("1 punkt za każde pełne 10 zł: 99.99 -> 9")
        void onePointPerFullTenZloty() {
            assertEquals(9, newLoyalty().pointsForOrder(Tier.STANDARD, pln("99.99")));
        }

        @Test
        @DisplayName("granica: 100.00 -> 10")
        void exactlyHundred() {
            assertEquals(10, newLoyalty().pointsForOrder(Tier.STANDARD, pln("100.00")));
        }

        @Test
        @DisplayName("stały klient dostaje punkty podwójnie")
        void regularGetsDouble() {
            assertEquals(20, newLoyalty().pointsForOrder(Tier.REGULAR, pln("100.00")));
        }

        @Test
        @DisplayName("zamówienie poniżej 10 zł nie daje punktów")
        void belowTenGivesNothing() {
            assertEquals(0, newLoyalty().pointsForOrder(Tier.REGULAR, pln("9.99")));
        }

        @Test
        @DisplayName("ujemna kwota: IllegalArgumentException z kwotą w komunikacie")
        void negativeAmountIsRejected() {
            var error = assertThrows(IllegalArgumentException.class,
                    () -> newLoyalty().pointsForOrder(Tier.STANDARD, pln("-1.00")));
            assertEquals("amount must not be negative: -1.00", error.getMessage());
        }

        @Test
        @DisplayName("brak poziomu klienta: NullPointerException, jak w start")
        void nullTierFails() {
            assertThrows(NullPointerException.class, () -> newLoyalty().pointsForOrder(null, pln("50.00")));
        }
    }

    @Nested
    @DisplayName("punkty przy zwrocie")
    class Returns {
        @Test
        @DisplayName("zwrot odbiera punkty z tym samym zaokrągleniem w dół: 19.99 -> -1")
        void returnTakesPointsBack() {
            assertEquals(-1, newLoyalty().pointsForReturn(Tier.STANDARD, pln("19.99")));
        }

        @Test
        @DisplayName("stałemu klientowi zwrot odbiera punkty podwójnie: 45.00 -> -8")
        void regularReturnTakesDouble() {
            assertEquals(-8, newLoyalty().pointsForReturn(Tier.REGULAR, pln("45.00")));
        }
    }

    @Nested
    @DisplayName("bonus za awans")
    class Bonus {
        /**
         * Łapie: Collapse Hierarchy, w którym zostaje domyślny hak z klasy bazowej ({@code return 0}),
         * a znika nadpisanie z podklasy.
         */
        @Test
        @DisplayName("awans na stałego klienta: 100 punktów")
        void regularGetsTierBonus() {
            assertEquals(100, newLoyalty().tierBonus(Tier.REGULAR));
        }

        @Test
        @DisplayName("poziom standardowy: brak bonusu")
        void standardGetsNoBonus() {
            assertEquals(0, newLoyalty().tierBonus(Tier.STANDARD));
        }
    }

    @Nested
    @DisplayName("struktura wariantu")
    class Structure {
        @Test
        @DisplayName("krok 1: nie ma fabryki bez reguły wyboru")
        void noFactory() {
            assumeTrue(stepsDone() >= 1, "fabryka usuwana w kroku 1");
            assertEquals(List.of(), filesMatching("Factory"));
        }

        /**
         * Łapie: „usunięcie” interfejsu przez pozostawienie go obok klasy albo przemianowanie (np. na {@code PointsRule})
         * przy wciąż jednej implementacji. Druga, pusta implementacja dodana „dla testu” przeszłaby - to sprawa przeglądu kodu.
         */
        @Test
        @DisplayName("krok 2: żaden interfejs wariantu nie ma dokładnie jednej implementacji")
        void noSingleImplementationInterface() {
            assumeTrue(stepsDone() >= 2, "interfejs usuwany w kroku 2");
            assertEquals(Map.of(), singleImplementationInterfaces());
        }

        @Test
        @DisplayName("krok 3: nie ma klas abstrakcyjnych z jedną podklasą")
        void noAbstractClasses() {
            assumeTrue(stepsDone() >= 3, "hierarchia spłaszczana w kroku 3");
            assertEquals(List.of(), filesMatching("abstract class"));
        }

        @Test
        @DisplayName("start ma wszystkie trzy warstwy (próbka dla porównania)")
        void startHasAllLayers() {
            assumeTrue(stepsDone() == 0, "tylko start");
            assertTrue(!filesMatching("Factory").isEmpty());
            assertTrue(!singleImplementationInterfaces().isEmpty());
            assertTrue(!filesMatching("abstract class").isEmpty());
        }
    }

    // --- czytanie źródeł wariantu (bez komentarzy) ---

    private Map<Path, String> variantCode() {
        Map<Path, String> code = new TreeMap<>();
        for (Path file : Sources.javaFiles(newLoyalty().getClass().getPackageName())) {
            code.put(file.getFileName(),
                    Sources.read(file).replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\\n]*", ""));
        }
        return code;
    }

    private List<String> filesMatching(String fragment) {
        List<String> files = new ArrayList<>();
        variantCode().forEach((file, code) -> {
            if (code.contains(fragment)) {
                files.add(file.toString());
            }
        });
        return files;
    }

    /** Interfejsy zadeklarowane w wariancie, które implementuje dokładnie jedna klasa wariantu. */
    private Map<String, String> singleImplementationInterfaces() {
        Map<Path, String> code = variantCode();
        Map<String, String> result = new TreeMap<>();
        Pattern declaration = Pattern.compile("\\binterface\\s+(\\w+)");
        for (String source : code.values()) {
            Matcher matcher = declaration.matcher(source);
            while (matcher.find()) {
                String name = matcher.group(1);
                Pattern implementation = Pattern.compile("class\\s+(\\w+)[^{]*\\bimplements\\b[^{]*\\b" + name + "\\b");
                List<String> implementations = new ArrayList<>();
                for (String other : code.values()) {
                    Matcher impl = implementation.matcher(other);
                    while (impl.find()) {
                        implementations.add(impl.group(1));
                    }
                }
                if (implementations.size() == 1) {
                    result.put(name, implementations.get(0));
                }
            }
        }
        return result;
    }
}
