package pl.training.exercises.m4.ex02_parcel_cost.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;

import pl.training.exercises.m4.ex02_parcel_cost.Parcel;
import pl.training.exercises.m4.ex02_parcel_cost.ParcelPricing;
import pl.training.exercises.m4.ex02_parcel_cost.ParcelQuote;

/**
 * Wycena paczki u kuriera. Tu pracujesz. Nie zmieniaj sygnatury konstruktora - używają go testy.
 */
public class ParcelCostCalculator implements ParcelPricing {
    private final Clock clock;

    public ParcelCostCalculator(Clock clock) {
        this.clock = clock;
    }

    @Override
    public ParcelQuote quote(Parcel parcel) {
        BigDecimal cost = parcel.weightKg()
                .max(BigDecimal.valueOf((long) parcel.lengthCm() * parcel.widthCm() * parcel.heightCm())
                        .divide(new BigDecimal("5000"), 2, RoundingMode.UP))
                .multiply(new BigDecimal("1.80")).add(new BigDecimal("9.99"))
                .add(parcel.address() != null && parcel.address().isRemote() ? new BigDecimal("15.00") : BigDecimal.ZERO);
        LocalDate pickup = LocalTime.now(clock).isBefore(LocalTime.of(15, 0))
                ? LocalDate.now(clock)
                : LocalDate.now(clock).plusDays(1);
        return new ParcelQuote(cost.setScale(2, RoundingMode.HALF_UP), pickup);
    }
}
