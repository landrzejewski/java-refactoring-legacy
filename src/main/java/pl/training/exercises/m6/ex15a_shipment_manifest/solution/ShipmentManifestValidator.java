package pl.training.exercises.m6.ex15a_shipment_manifest.solution;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import pl.training.exercises.m6.ex15a_shipment_manifest.Manifest;
import pl.training.exercises.m6.ex15a_shipment_manifest.ManifestValidation;
import pl.training.exercises.m6.ex15a_shipment_manifest.Parcel;

/**
 * Rozwiązanie: metody pomocnicze dopisują problemy do {@link ManifestProblems} i nie znają formatu wyniku.
 * Wyjątek z {@code checkPickup} nadal propaguje, a częściowo wypełniony parametr przepada razem z wywołaniem.
 */
public class ShipmentManifestValidator implements ManifestValidation {
    private static final Set<String> CARRIERS = Set.of("INPOST", "DPD", "POCZTA");
    private static final BigDecimal MAX_WEIGHT_KG = new BigDecimal("31.5");
    private static final int MAX_PARCELS = 20;

    private final Clock clock;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShipmentManifestValidator(Clock clock) {
        this.clock = clock;
    }

    @Override
    public String validate(Manifest manifest) {
        ManifestProblems problems = new ManifestProblems();
        checkCarrier(manifest.carrier(), problems);
        checkParcels(manifest.parcels(), problems);
        checkPickup(manifest.pickupDate(), problems);
        return problems.report();
    }

    void checkCarrier(String carrier, ManifestProblems problems) {
        if (carrier == null || carrier.isBlank()) {
            problems.add("missing carrier");
        } else if (!CARRIERS.contains(carrier)) {
            problems.add("unknown carrier " + carrier);
        }
    }

    void checkParcels(List<Parcel> parcels, ManifestProblems problems) {
        if (parcels.isEmpty()) {
            problems.add("no parcels");
            return;
        }
        for (Parcel parcel : parcels) {
            if (parcel.label() == null || parcel.label().isBlank()) {
                problems.add("parcel " + parcel.id() + ": no label");
            }
            if (parcel.weightKg().compareTo(MAX_WEIGHT_KG) > 0) {
                problems.add("parcel " + parcel.id() + ": overweight " + parcel.weightKg() + " kg");
            }
        }
        if (parcels.size() > MAX_PARCELS) {
            problems.add("too many parcels: " + parcels.size());
        }
    }

    /** {@code LocalDate.parse} rzuca DateTimeParseException dla daty w złym formacie - walidacja nie zwraca wtedy wyniku. */
    void checkPickup(String pickupDate, ManifestProblems problems) {
        LocalDate date = LocalDate.parse(pickupDate);
        if (date.isBefore(LocalDate.now(clock))) {
            problems.add("pickup date in the past");
        }
    }
}
