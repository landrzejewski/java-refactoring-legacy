package pl.training.exercises.m7.ex07_parcel_dispatcher.solution;

import java.util.Locale;

import pl.training.exercises.m7.ex07_parcel_dispatcher.CarrierDirectory;
import pl.training.exercises.m7.ex07_parcel_dispatcher.DispatchResult;
import pl.training.exercises.m7.ex07_parcel_dispatcher.Metrics;
import pl.training.exercises.m7.ex07_parcel_dispatcher.Parcel;

/**
 * Rozwiązanie: decyzja wyodrębniona do {@link #decide}, licznik zostaje w {@link #dispatch}, a warunki
 * są strażnikami w kolejności z oryginału.
 */
public class ParcelDispatcher {
    private static final int MAX_WEIGHT_GRAMS = 30_000; // limit kuriera: 30 kg włącznie

    private final CarrierDirectory carriers;
    private final Metrics metrics;

    public ParcelDispatcher(CarrierDirectory carriers, Metrics metrics) {
        this.carriers = carriers;
        this.metrics = metrics;
    }

    public DispatchResult dispatch(Parcel parcel) {
        DispatchResult result = decide(parcel);
        metrics.increment("dispatch." + result.name().toLowerCase(Locale.ROOT)); // dla każdego wyniku
        return result;
    }

    private DispatchResult decide(Parcel parcel) {
        if (parcel == null) {
            return DispatchResult.NO_PARCEL;
        }
        // De Morgan: !(kod != null && !kod.isBlank()) == (kod == null || kod.isBlank())
        if (parcel.postalCode() == null || parcel.postalCode().isBlank()) {
            return DispatchResult.MISSING_ADDRESS;
        }
        if (parcel.weightGrams() > MAX_WEIGHT_GRAMS) { // zaprzeczenie <= to >
            return DispatchResult.TOO_HEAVY;
        }
        String carrier = carriers.carrierFor(parcel.postalCode());
        if (carrier == null) {
            return DispatchResult.NO_CARRIER;
        }
        parcel.assignCarrier(carrier);
        return DispatchResult.DISPATCHED;
    }
}
