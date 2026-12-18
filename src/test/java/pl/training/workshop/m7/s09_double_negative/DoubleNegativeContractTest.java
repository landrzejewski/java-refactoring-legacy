package pl.training.workshop.m7.s09_double_negative;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Reguły kuponu przed usunięciem zaprzeczeń (slajd 7.9). Wszystkie warianty muszą dać te same odpowiedzi:
 * usunięcie podwójnego zaprzeczenia to refaktoryzacja, więc żaden test nie ma tu hooka.
 */
abstract class DoubleNegativeContractTest {
    static final LocalDate LAST_DAY = LocalDate.of(2026, 3, 31);
    static final LocalDate DAY_AFTER = LAST_DAY.plusDays(1);

    /** Hook wariantu: klient z CRM ({@code notActive}, {@code notBlocked}) i kupon ważny do {@code validUntil}. */
    protected abstract CouponCase newCase(String customerId, boolean notActive, Boolean notBlocked, LocalDate validUntil);

    private CouponCase activeCustomer() {
        return newCase("C-17", false, null, LAST_DAY);
    }

    @Nested
    @DisplayName("granica ważności kuponu")
    class ExpiryBoundary {
        /** Łapie {@code isExpired} zapisane jako {@code !day.isBefore(validUntil)}: kupon „wygasa” w ostatnim dniu. */
        @Test
        @DisplayName("kupon jest ważny w dniu validUntil")
        void couponUsableOnLastDay() {
            assertTrue(activeCustomer().canUse().test(LAST_DAY));
        }

        @Test
        @DisplayName("dzień po validUntil kupon jest przeterminowany")
        void couponExpiredDayAfter() {
            assertFalse(activeCustomer().canUse().test(DAY_AFTER));
        }

        /** Ta sama granica od drugiej strony: wiadomość o wygaśnięciu nie może wyjść w ostatnim dniu ważności. */
        @Test
        @DisplayName("wiadomość o wygaśnięciu: nie w ostatnim dniu, tak dzień później")
        void expiryNoticeStartsDayAfter() {
            CouponCase coupon = activeCustomer();
            assertFalse(coupon.expiryNotice().test(LAST_DAY));
            assertTrue(coupon.expiryNotice().test(DAY_AFTER));
        }
    }

    /**
     * Każda kombinacja aktywny/przeterminowany. Łapie odwrócenie, które zgubiło jedno {@code !}, oraz zmianę nazwy
     * pola {@code notActive} na {@code active} bez odwrócenia wartości w konstruktorze.
     */
    @ParameterizedTest(name = "notActive={0}, dzień={1}: canUse={2}, wiadomość={3}")
    @CsvSource({
            "false, 2026-03-31, true,  false",
            "false, 2026-04-01, false, true",
            "true,  2026-03-31, false, false",
            "true,  2026-04-01, false, false"
    })
    @DisplayName("uprawnienie i wiadomość dla każdej kombinacji aktywny/przeterminowany")
    void eligibilityForEveryCombination(boolean notActive, LocalDate day, boolean canUse, boolean notice) {
        CouponCase coupon = newCase("C-17", notActive, null, LAST_DAY);
        assertEquals(canUse, coupon.canUse().test(day));
        assertEquals(notice, coupon.expiryNotice().test(day));
    }

    @Nested
    @DisplayName("Boolean notBlocked")
    class NotBlocked {
        /** Łapie {@code !customer.notBlocked()} albo {@code isBlocked() { return !notBlocked; }}: NPE przy {@code null}. */
        @Test
        @DisplayName("null (nigdy nie sprawdzano) dalej oznacza dozwolony, bez NullPointerException")
        void neverCheckedCustomerIsAllowed() {
            assertTrue(newCase("C-18", false, null, LAST_DAY).canUse().test(LAST_DAY));
        }

        @Test
        @DisplayName("notBlocked=false blokuje, notBlocked=true pozwala")
        void blockedCustomerIsRejected() {
            assertFalse(newCase("C-19", false, false, LAST_DAY).canUse().test(LAST_DAY));
            assertTrue(newCase("C-20", false, true, LAST_DAY).canUse().test(LAST_DAY));
        }
    }

    @Nested
    @DisplayName("zapis pola i format danych")
    class StoredValue {
        /** Łapie odwrócenie pola zrobione w konstruktorze, ale zapomniane w {@code suspend()}. */
        @Test
        @DisplayName("zawieszony klient nie może użyć kuponu i nie dostaje wiadomości")
        void suspendedCustomerIsNotEligible() {
            CouponCase coupon = activeCustomer();
            coupon.suspend().run();
            assertFalse(coupon.canUse().test(LAST_DAY));
            assertFalse(coupon.expiryNotice().test(DAY_AFTER));
        }

        /** Łapie zmianę formatu przy okazji: klucz {@code "active"} zamiast {@code "notActive"} albo nieodwróconą wartość. */
        @Test
        @DisplayName("toLegacyJson nadal emituje \"notActive\" w starym znaczeniu")
        void legacyJsonKeepsNotActive() {
            CouponCase coupon = activeCustomer();
            assertEquals("{\"id\":\"C-17\",\"notActive\":false,\"notBlocked\":null}", coupon.legacyJson().get());
            coupon.suspend().run();
            assertEquals("{\"id\":\"C-17\",\"notActive\":true,\"notBlocked\":null}", coupon.legacyJson().get());
        }

        @Test
        @DisplayName("nieaktywny klient z CRM wraca do JSON jako notActive=true")
        void inactiveCustomerRoundTrip() {
            assertEquals("{\"id\":\"C-21\",\"notActive\":true,\"notBlocked\":false}",
                    newCase("C-21", true, false, LAST_DAY).legacyJson().get());
        }
    }
}
