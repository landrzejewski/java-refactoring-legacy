package pl.training.workshop.m1.s06_software_aging.step3;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;

/**
 * Dopłata świąteczna - jedna reguła zamiast dwóch kopii (cost i estimate). Ma własne testy
 * ({@code Step3Test.HolidaySurchargeRule}): następny zespół, który jej potrzebuje, może jej użyć bez strachu,
 * więc nie musi jej kopiować. To zmiana mechanizmu, który wytworzył kopię, a nie tylko usunięcie skutku.
 */
public final class HolidaySurcharge {
    public static final BigDecimal AMOUNT = new BigDecimal("5.00");
    static final int LAST_DAY = 24;

    private HolidaySurcharge() {
    }

    /** Od 1 do 24 grudnia włącznie. */
    public static boolean appliesOn(LocalDate date) {
        return date.getMonth() == Month.DECEMBER && date.getDayOfMonth() <= LAST_DAY;
    }

    /** Doliczana zawsze, także do darmowej dostawy. */
    public static BigDecimal addTo(BigDecimal cost, LocalDate date) {
        return appliesOn(date) ? cost.add(AMOUNT) : cost;
    }
}
