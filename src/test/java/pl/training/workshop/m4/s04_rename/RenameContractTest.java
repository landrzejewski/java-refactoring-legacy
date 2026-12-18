package pl.training.workshop.m4.s04_rename;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Zachowanie programu lojalnościowego zapisane przed zmianami nazw (slajdy 4.4). Testy grają rolę klientów
 * zewnętrznych: wołają starą nazwę {@code calc}, czytają JSON i używają pliku konfiguracji
 * {@code src/test/resources/m4/s04_loyalty.properties}.
 */
abstract class RenameContractTest {
    private static final Order SMALL = new Order("K-17", "Anna Nowak", new BigDecimal("129.99"));
    private static final Order LARGE = new Order("K-17", "Anna Nowak", new BigDecimal("500.00"));

    protected abstract LoyaltyApi newLoyalty(Properties config);

    protected abstract Checkout newCheckout(LoyaltyApi loyalty);

    /** Czy wariant jest już w okresie przejściowym nazwy publicznej (od kroku 3). */
    protected boolean publicMethodMigrated() {
        return false;
    }

    static Properties config() {
        Properties config = new Properties();
        try (Reader reader = new InputStreamReader(Objects.requireNonNull(
                RenameContractTest.class.getResourceAsStream("/m4/s04_loyalty.properties")), StandardCharsets.UTF_8)) {
            config.load(reader);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return config;
    }

    @Test
    @DisplayName("stara nazwa calc działa w każdym wariancie: 1 pkt za pełne 10 zł")
    void calcStillWorksForExternalClients() {
        assertEquals(12, newLoyalty(config()).calc(SMALL));
    }

    @Test
    @DisplayName("reguła z konfiguracji: od 500 zł punkty podwójne")
    void ruleFromConfigurationDoublesLargeOrders() {
        LoyaltyApi loyalty = newLoyalty(config());
        assertEquals(100, loyalty.calc(LARGE));
        assertEquals(49, loyalty.calc(new Order("K-17", "Anna Nowak", new BigDecimal("499.99"))));
    }

    /**
     * Łapie zmianę nazwy klasy reguły w IDE bez zmiany konfiguracji: {@code Class.forName} szuka nazwy
     * zapisanej tekstem w pliku properties, a IDE tego odwołania nie widzi.
     */
    @Test
    @DisplayName("klasa reguły wskazana w konfiguracji ładuje się")
    void configuredRuleClassLoads() {
        LoyaltyApi loyalty = newLoyalty(config());
        loyalty.award(SMALL);
        assertEquals(12, loyalty.balance("K-17"));
    }

    @Test
    @DisplayName("nieznana klasa w konfiguracji: błąd przy uruchomieniu z nazwą klasy w komunikacie")
    void unknownRuleClassFailsAtStartup() {
        Properties config = new Properties();
        config.setProperty("loyalty.points-rule", "NoSuchRule");
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> newLoyalty(config));
        assertEquals("nie można załadować reguły punktów NoSuchRule", error.getMessage());
    }

    @Test
    @DisplayName("punkty sumują się na koncie klienta")
    void pointsAccumulate() {
        LoyaltyApi loyalty = newLoyalty(config());
        loyalty.award(SMALL);
        loyalty.award(LARGE);
        assertEquals(112, loyalty.balance("K-17"));
        assertEquals(0, loyalty.balance("K-99"));
    }

    @Test
    @DisplayName("moduł zamówień potwierdza punkty i saldo")
    void checkoutConfirmsPoints() {
        Checkout checkout = newCheckout(newLoyalty(config()));
        assertEquals("Zamówienie dla Anna Nowak: +12 pkt, saldo 12", checkout.confirm(SMALL));
        assertEquals("Zamówienie dla Anna Nowak: +100 pkt, saldo 112", checkout.confirm(LARGE));
    }

    /**
     * Łapie zmianę nazwy pola {@code cstNm} bez zachowania nazwy zewnętrznej: eksport czyta pola przez
     * refleksję, więc po ⇧F6 klucz zmieniłby się na {@code customer_name}, a CRM przestałby go znajdować.
     */
    @Test
    @DisplayName("JSON dla CRM: klucz cst_nm bez zmian")
    void exportKeepsExternalKey() {
        LoyaltyApi loyalty = newLoyalty(config());
        loyalty.award(SMALL);
        assertEquals("{\"cst_nm\":\"Anna Nowak\",\"points\":12}", loyalty.exportAccount("K-17"));
    }

    /** Od kroku 3: nowa nazwa istnieje, a stara jest oznaczona jako przestarzała i nadal działa. */
    @Test
    @DisplayName("okres przejściowy: pointsFor istnieje, calc jest @Deprecated (od kroku 3)")
    void publicRenameUsesTransitionPeriod() throws NoSuchMethodException {
        Class<?> variant = newLoyalty(config()).getClass();
        Method calc = variant.getMethod("calc", Order.class);
        if (publicMethodMigrated()) {
            assertTrue(calc.isAnnotationPresent(Deprecated.class), "calc powinna być @Deprecated");
            assertEquals(int.class, variant.getMethod("pointsFor", Order.class).getReturnType());
        } else {
            assertThrows(NoSuchMethodException.class, () -> variant.getMethod("pointsFor", Order.class));
        }
    }
}
