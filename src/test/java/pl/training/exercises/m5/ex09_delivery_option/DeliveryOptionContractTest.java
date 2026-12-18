package pl.training.exercises.m5.ex09_delivery_option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Set;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

/**
 * Sposoby dostawy i ich dwaj klienci. Wspólne dla start (Twój kod) i solution. {@code O} to
 * {@code DeliveryOption} wariantu: klienci są wołani przez typ bazowy.
 */
abstract class DeliveryOptionContractTest<O> {
    protected abstract Class<O> optionType();

    protected abstract O courier(String address);

    protected abstract O locker(String lockerId);

    protected abstract O pickup(String storeId);

    protected abstract int etaDays(O option);

    protected abstract BigDecimal cost(O option);

    /** Klasy, których {@code switch} po sposobie dostawy nie może mieć gałęzi {@code default}. */
    protected Set<String> classesWithExhaustiveSwitch() {
        return Set.of();
    }

    /** Sposób dostawy spoza znanej listy (dynamiczne proxy - dla interfejsu sealed nie powstanie). */
    private O unknownOption() {
        Class<O> type = optionType();
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, (self, method, args) -> {
            throw new UnsupportedOperationException(method.getName());
        }));
    }

    @Nested
    @DisplayName("czas i koszt dostawy")
    class EtaAndCost {
        @Test
        @DisplayName("kurier: 1 dzień, 16,99")
        void courierTakesOneDay() {
            assertEquals(1, etaDays(courier("Kraków, Długa 1")));
            assertEquals(new BigDecimal("16.99"), cost(courier("Kraków, Długa 1")));
        }

        @Test
        @DisplayName("paczkomat: 2 dni, 11,99")
        void lockerTakesTwoDays() {
            assertEquals(2, etaDays(locker("KRA01M")));
            assertEquals(new BigDecimal("11.99"), cost(locker("KRA01M")));
        }

        @Test
        @DisplayName("odbiór osobisty: od ręki w Warszawie, 3 dni gdzie indziej, bez opłaty")
        void pickupDependsOnStore() {
            assertEquals(0, etaDays(pickup("WAW-2")));
            assertEquals(3, etaDays(pickup("GDA-1")));
            assertEquals(BigDecimal.ZERO, cost(pickup("WAW-2")));
        }
    }

    @Nested
    @DisplayName("nieznany sposób dostawy")
    class UnknownOption {
        @Test
        @DisplayName("czas dostawy: IllegalArgumentException w czasie działania")
        void etaRejectsUnknownOption() {
            assumeFalse(optionType().isSealed(), "DeliveryOption jest sealed - nieznanego sposobu dostawy nie da się utworzyć");
            var error = assertThrows(IllegalArgumentException.class, () -> etaDays(unknownOption()));
            assertTrue(error.getMessage().startsWith("unknown delivery option: "), error.getMessage());
        }

        /** Cicha wartość domyślna: odpowiednik gałęzi {@code default}, która wyłącza kontrolę kompletności. */
        @Test
        @DisplayName("koszt: po cichu cena uśredniona 14,99")
        void costSilentlyFallsBack() {
            assumeFalse(optionType().isSealed(), "DeliveryOption jest sealed - nieznanego sposobu dostawy nie da się utworzyć");
            assertEquals(new BigDecimal("14.99"), cost(unknownOption()));
        }

        /** Łapie zamianę łańcucha na {@code switch} z pozostawionym {@code default}. */
        @Test
        @DisplayName("wyczerpujące switch nie mają gałęzi default")
        void exhaustiveSwitchesHaveNoDefault() {
            Path dir = Sources.dirOf(optionType().getPackageName());
            for (String name : classesWithExhaustiveSwitch()) {
                String source = Sources.read(dir.resolve(name + ".java"));
                assertTrue(source.contains("switch (option)"), name + " powinien używać switch");
                assertFalse(Pattern.compile("default\\s*->").matcher(source).find(), name + " ma gałąź default");
            }
        }
    }
}
