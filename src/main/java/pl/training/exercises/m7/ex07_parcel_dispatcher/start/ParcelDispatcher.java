package pl.training.exercises.m7.ex07_parcel_dispatcher.start;

import java.util.Locale;

import pl.training.exercises.m7.ex07_parcel_dispatcher.CarrierDirectory;
import pl.training.exercises.m7.ex07_parcel_dispatcher.DispatchResult;
import pl.training.exercises.m7.ex07_parcel_dispatcher.Metrics;
import pl.training.exercises.m7.ex07_parcel_dispatcher.Parcel;

/**
 * Nadawanie paczek. Strzałka z pięcioma wynikami i licznikiem na końcu metody. Tu pracujesz.
 * Punkt wejścia: konstruktor {@code ParcelDispatcher(CarrierDirectory, Metrics)} - nie zmieniaj.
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
        DispatchResult result;
        if (parcel != null) {
            if (parcel.postalCode() != null && !parcel.postalCode().isBlank()) {
                if (parcel.weightGrams() <= MAX_WEIGHT_GRAMS) {
                    String carrier = carriers.carrierFor(parcel.postalCode());
                    if (carrier != null) {
                        parcel.assignCarrier(carrier);
                        result = DispatchResult.DISPATCHED;
                    } else {
                        result = DispatchResult.NO_CARRIER;
                    }
                } else {
                    result = DispatchResult.TOO_HEAVY;
                }
            } else {
                result = DispatchResult.MISSING_ADDRESS;
            }
        } else {
            result = DispatchResult.NO_PARCEL;
        }
        metrics.increment("dispatch." + result.name().toLowerCase(Locale.ROOT));
        return result;
    }
}
