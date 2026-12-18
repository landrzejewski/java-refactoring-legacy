package pl.training.workshop.m1.s06_software_aging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;
import pl.training.workshop.m1.s06_software_aging.step3.HolidaySurcharge;

/** Krok 3 dodaje wspólną regułę świąteczną - z własnymi testami. To zmiana mechanizmu, nie tylko skutku. */
@DisplayName("m1/s06 step3")
final class Step3Test extends ShippingPatchesContractTest {
    @Override
    protected ShippingCosts calculator() {
        return new pl.training.workshop.m1.s06_software_aging.step3.ShippingCostCalculator();
    }

    @Nested
    @DisplayName("reguła wspólna: HolidaySurcharge")
    class HolidaySurchargeRule {
        @Test
        @DisplayName("obowiązuje 1 i 24 grudnia")
        void appliesOnFirstAndLastDay() {
            assertTrue(HolidaySurcharge.appliesOn(LocalDate.of(2025, 12, 1)));
            assertTrue(HolidaySurcharge.appliesOn(LocalDate.of(2025, 12, 24)));
        }

        @Test
        @DisplayName("nie obowiązuje 30 listopada i 25 grudnia")
        void doesNotApplyOutside() {
            assertFalse(HolidaySurcharge.appliesOn(LocalDate.of(2025, 11, 30)));
            assertFalse(HolidaySurcharge.appliesOn(LocalDate.of(2025, 12, 25)));
        }

        /** Mechanizm ze slajdu 1.6: bez testów wspólnej reguły kopiowanie było racjonalne. Teraz nie jest potrzebne. */
        @Test
        @DisplayName("data świąteczna występuje tylko w HolidaySurcharge - żadnej nowej kopii")
        void holidayDateLivesInOnePlace() {
            Pattern december = Pattern.compile("DECEMBER|getMonthValue\\(\\)\\s*==\\s*12");
            List<String> files = Sources.javaFiles("pl.training.workshop.m1.s06_software_aging.step3").stream()
                    .filter(file -> december.matcher(Sources.read(file)).find())
                    .map(Path::getFileName).map(Path::toString).toList();
            assertEquals(List.of("HolidaySurcharge.java"), files);
        }
    }
}
