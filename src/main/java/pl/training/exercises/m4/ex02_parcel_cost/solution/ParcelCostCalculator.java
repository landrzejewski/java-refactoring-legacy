package pl.training.exercises.m4.ex02_parcel_cost.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import pl.training.exercises.m4.ex02_parcel_cost.Parcel;
import pl.training.exercises.m4.ex02_parcel_cost.ParcelPricing;
import pl.training.exercises.m4.ex02_parcel_cost.ParcelQuote;

/**
 * Rozwiązanie: części formuły jako zmienne {@code final}, liczby jako stałe nazwane według roli.
 *
 * <p>Ochrona {@code address != null} siedzi w tym samym wyrażeniu co {@code isRemote()}. Zegar jest
 * czytany raz - to świadoma zmiana zachowania (inny dzień odbioru o północy), osobny commit i osobny
 * test w {@code SolutionTest}.
 */
public class ParcelCostCalculator implements ParcelPricing {
    private static final BigDecimal VOLUMETRIC_DIVISOR = new BigDecimal("5000");
    private static final BigDecimal RATE_PER_KG = new BigDecimal("1.80");
    private static final BigDecimal BASE_FEE = new BigDecimal("9.99");
    private static final BigDecimal REMOTE_AREA_SURCHARGE = new BigDecimal("15.00");
    private static final LocalTime PICKUP_CUTOFF = LocalTime.of(15, 0);

    private final Clock clock;

    public ParcelCostCalculator(Clock clock) {
        this.clock = clock;
    }

    @Override
    public ParcelQuote quote(Parcel parcel) {
        final BigDecimal volumeCm3 = BigDecimal.valueOf((long) parcel.lengthCm() * parcel.widthCm() * parcel.heightCm());
        final BigDecimal volumetricWeight = volumeCm3.divide(VOLUMETRIC_DIVISOR, 2, RoundingMode.UP);
        final BigDecimal billableWeight = parcel.weightKg().max(volumetricWeight);
        final boolean remoteArea = parcel.address() != null && parcel.address().isRemote();
        final BigDecimal surcharge = remoteArea ? REMOTE_AREA_SURCHARGE : BigDecimal.ZERO;
        final BigDecimal cost = billableWeight.multiply(RATE_PER_KG).add(BASE_FEE).add(surcharge);

        final LocalDateTime now = LocalDateTime.now(clock);
        final LocalDate pickup = now.toLocalTime().isBefore(PICKUP_CUTOFF)
                ? now.toLocalDate()
                : now.toLocalDate().plusDays(1);
        return new ParcelQuote(cost.setScale(2, RoundingMode.HALF_UP), pickup);
    }
}
