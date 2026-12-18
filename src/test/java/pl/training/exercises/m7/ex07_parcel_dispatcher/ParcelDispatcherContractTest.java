package pl.training.exercises.m7.ex07_parcel_dispatcher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Zachowanie nadawania paczek przed spłaszczeniem warunków: każdy wynik, kolejność przy wielu naruszeniach,
 * granica wagi, licznik dla każdej ścieżki i to, kiedy katalog przewoźników w ogóle jest pytany.
 */
abstract class ParcelDispatcherContractTest {
    private final EventLog log = new EventLog();

    private final CarrierDirectory carriers = postalCode -> {
        log.record("lookup " + postalCode);
        return postalCode.startsWith("00") ? "KURIER-WAW" : null;
    };

    private final Metrics metrics = counter -> log.record("metric " + counter);

    protected abstract Dispatcher dispatcher(CarrierDirectory carriers, Metrics metrics);

    /** Wspólny typ wariantów. */
    protected interface Dispatcher {
        DispatchResult dispatch(Parcel parcel);
    }

    private DispatchResult dispatch(Parcel parcel) {
        return dispatcher(carriers, metrics).dispatch(parcel);
    }

    @Test
    @DisplayName("paczka do Warszawy - DISPATCHED z przewoźnikiem")
    void dispatched() {
        Parcel parcel = new Parcel("P1", "00-950", 1_200);
        assertEquals(DispatchResult.DISPATCHED, dispatch(parcel));
        assertEquals("KURIER-WAW", parcel.carrier());
        assertEquals(List.of("lookup 00-950", "metric dispatch.dispatched"), log.events());
    }

    @Test
    @DisplayName("brak paczki - NO_PARCEL")
    void noParcel() {
        assertEquals(DispatchResult.NO_PARCEL, dispatch(null));
    }

    @Test
    @DisplayName("brak kodu pocztowego albo sam odstęp - MISSING_ADDRESS")
    void missingAddress() {
        assertEquals(DispatchResult.MISSING_ADDRESS, dispatch(new Parcel("P2", null, 500)));
        assertEquals(DispatchResult.MISSING_ADDRESS, dispatch(new Parcel("P3", "  ", 500)));
    }

    @Test
    @DisplayName("nikt nie obsługuje kodu - NO_CARRIER, paczka bez przewoźnika")
    void noCarrier() {
        Parcel parcel = new Parcel("P4", "80-001", 500);
        assertEquals(DispatchResult.NO_CARRIER, dispatch(parcel));
        assertNull(parcel.carrier());
    }

    /** Łapie odwrócenie {@code <=} jako {@code >=}: paczka ważąca dokładnie limit byłaby „za ciężka”. */
    @Test
    @DisplayName("dokładnie 30 kg - DISPATCHED, 30,001 kg - TOO_HEAVY (granica)")
    void weightLimitIsInclusive() {
        assertEquals(DispatchResult.DISPATCHED, dispatch(new Parcel("P5", "00-001", 30_000)));
        assertEquals(DispatchResult.TOO_HEAVY, dispatch(new Parcel("P6", "00-001", 30_001)));
    }

    /** Łapie zamianę kolejności strażników adresu i wagi. */
    @Test
    @DisplayName("bez adresu i za ciężka - MISSING_ADDRESS (kolejność strażników)")
    void missingAddressWinsOverWeight() {
        assertEquals(DispatchResult.MISSING_ADDRESS, dispatch(new Parcel("P7", "", 99_000)));
    }

    /** Łapie sprawdzanie przewoźnika przed wagą: katalog byłby pytany o paczkę, której i tak nie nadamy. */
    @Test
    @DisplayName("za ciężka paczka nie trafia do katalogu przewoźników")
    void tooHeavyParcelIsNotLookedUp() {
        dispatch(new Parcel("P8", "00-001", 45_000));
        assertEquals(List.of("metric dispatch.too_heavy"), log.events());
    }

    /** Łapie wczesny {@code return} w metodzie, która sama zwiększa licznik. */
    @Test
    @DisplayName("licznik dla każdego wyniku, także wczesnych")
    void everyResultIsCounted() {
        dispatch(null);
        dispatch(new Parcel("P9", null, 500));
        dispatch(new Parcel("P10", "00-001", 45_000));
        assertEquals(List.of("metric dispatch.no_parcel", "metric dispatch.missing_address",
                "metric dispatch.too_heavy"), log.eventsStartingWith("metric"));
    }
}
