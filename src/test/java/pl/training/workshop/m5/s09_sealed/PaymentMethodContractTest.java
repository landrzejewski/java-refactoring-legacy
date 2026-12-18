package pl.training.workshop.m5.s09_sealed;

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
 * Metody płatności i ich trzej klienci: opłata, etykieta, termin rozliczenia. Wspólne dla start i kroków.
 *
 * <p>Typ {@code M} to {@code PaymentMethod} danego wariantu - testy wołają klientów przez typ bazowy.
 * Hooki w podklasach różnią się tylko pakietem: konstruktory {@code Card(String)}, {@code Transfer(String)},
 * {@code Blik(String)} istnieją tak samo w klasach (start) i w rekordach (od kroku 1).
 */
abstract class PaymentMethodContractTest<M> {
    private static final BigDecimal AMOUNT = new BigDecimal("200.00");

    protected abstract Class<M> paymentMethodType();

    protected abstract M card(String number);

    protected abstract M transfer(String iban);

    protected abstract M blik(String phone);

    protected abstract BigDecimal fee(M method, BigDecimal amount);

    protected abstract String label(M method);

    protected abstract int settlementDays(M method);

    /** Klasy wariantu, których {@code switch} po metodzie płatności ma już nie mieć gałęzi {@code default}. */
    protected Set<String> classesWithExhaustiveSwitch() {
        return Set.of();
    }

    /**
     * Implementacja spoza znanej listy, np. dopisana przez inny zespół. Powstaje jako dynamiczne proxy, bo klasa
     * testowa {@code implements PaymentMethod} przestałaby się kompilować po zamknięciu hierarchii. Dla
     * interfejsu {@code sealed} proxy nie da się utworzyć - i o to chodzi.
     */
    private M unknownMethod() {
        Class<M> type = paymentMethodType();
        Object proxy = Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, (self, method, args) -> {
            throw new UnsupportedOperationException(method.getName());
        });
        return type.cast(proxy);
    }

    @Nested
    @DisplayName("opłata operatora")
    class Fees {
        @Test
        @DisplayName("karta: 1,5% kwoty, zaokrąglone do grosza")
        void cardFeeIsPercentage() {
            assertEquals(new BigDecimal("3.00"), fee(card("4111111111111111"), AMOUNT));
            assertEquals(new BigDecimal("0.50"), fee(card("4111111111111111"), new BigDecimal("33.30")));
        }

        @Test
        @DisplayName("przelew: stała opłata 1,00")
        void transferFeeIsFlat() {
            assertEquals(new BigDecimal("1.00"), fee(transfer("PL61109010140000071219812874"), AMOUNT));
        }

        @Test
        @DisplayName("BLIK: bez opłaty")
        void blikIsFree() {
            assertEquals(BigDecimal.ZERO, fee(blik("600100200"), AMOUNT));
        }
    }

    @Nested
    @DisplayName("etykieta i termin rozliczenia")
    class LabelsAndSettlement {
        @Test
        @DisplayName("etykieta każdej metody")
        void labelForEveryMethod() {
            assertEquals("Karta **** 1111", label(card("4111111111111111")));
            assertEquals("Przelew z rachunku PL61109010140000071219812874", label(transfer("PL61109010140000071219812874")));
            assertEquals("BLIK, telefon 600100200", label(blik("600100200")));
        }

        @Test
        @DisplayName("termin rozliczenia każdej metody")
        void settlementDaysForEveryMethod() {
            assertEquals(2, settlementDays(card("4111111111111111")));
            assertEquals(1, settlementDays(transfer("PL61109010140000071219812874")));
            assertEquals(0, settlementDays(blik("600100200")));
        }
    }

    @Nested
    @DisplayName("hierarchia otwarta i zamknięta")
    class OpenAndSealed {
        /**
         * Hierarchia otwarta: nowa implementacja kompiluje się, a łańcuch {@code instanceof} odrzuca ją dopiero
         * w czasie działania. Od kroku 2 (sealed) takiej implementacji nie da się utworzyć, więc test jest pomijany.
         */
        @Test
        @DisplayName("nieznana implementacja: IllegalArgumentException w czasie działania")
        void unknownMethodIsRejectedAtRuntime() {
            assumeFalse(paymentMethodType().isSealed(), "PaymentMethod jest sealed - nieznanej implementacji nie da się utworzyć");
            M unknown = unknownMethod();
            var feeError = assertThrows(IllegalArgumentException.class, () -> fee(unknown, AMOUNT));
            assertTrue(feeError.getMessage().startsWith("unsupported payment method: "), feeError.getMessage());
            assertThrows(IllegalArgumentException.class, () -> label(unknown));
        }

        /**
         * Gałąź {@code default} połyka nową metodę bez słowa: dostaje „ostrożne” 5 dni. Tak działa start i każdy
         * krok przed usunięciem {@code default}. Pokazuje, dlaczego {@code default} wyłącza kontrolę kompilatora.
         */
        @Test
        @DisplayName("default po cichu obsługuje nieznaną implementację (5 dni)")
        void defaultBranchSilentlyHandlesUnknownMethod() {
            assumeFalse(paymentMethodType().isSealed(), "PaymentMethod jest sealed - nieznanej implementacji nie da się utworzyć");
            assertEquals(5, settlementDays(unknownMethod()));
        }

        @Test
        @DisplayName("proxy (obca implementacja w czasie działania) nie powstanie dla interfejsu sealed")
        void sealedInterfaceRejectsForeignImplementations() {
            if (paymentMethodType().isSealed()) {
                assertThrows(IllegalArgumentException.class, PaymentMethodContractTest.this::unknownMethod);
            } else {
                assertTrue(paymentMethodType().isInstance(unknownMethod()), "otwarta hierarchia przyjmuje obcą implementację");
            }
        }

        /**
         * Łapie naiwny ruch: zamiana łańcucha {@code instanceof} na {@code switch}, ale z pozostawionym
         * {@code default -> throw ...}. Kod się kompiluje i testy zachowania przechodzą, lecz nowy podtyp znów
         * wyjdzie dopiero w czasie działania. Dlatego ten test czyta źródła wariantu.
         */
        @Test
        @DisplayName("wyczerpujące switch nie mają gałęzi default")
        void exhaustiveSwitchesHaveNoDefault() {
            Path dir = Sources.dirOf(paymentMethodType().getPackageName());
            Pattern defaultBranch = Pattern.compile("default\\s*->");
            for (String name : classesWithExhaustiveSwitch()) {
                String source = Sources.read(dir.resolve(name + ".java"));
                assertTrue(source.contains("switch (method)"), name + " powinien używać switch");
                assertFalse(defaultBranch.matcher(source).find(), name + " ma gałąź default");
            }
        }
    }
}
