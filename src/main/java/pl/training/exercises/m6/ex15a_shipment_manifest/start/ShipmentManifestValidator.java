package pl.training.exercises.m6.ex15a_shipment_manifest.start;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import pl.training.exercises.m6.ex15a_shipment_manifest.Manifest;
import pl.training.exercises.m6.ex15a_shipment_manifest.ManifestValidation;
import pl.training.exercises.m6.ex15a_shipment_manifest.Parcel;

/**
 * Walidator manifestu nadania. Każda metoda pomocnicza zwraca fragment zakończony {@code "; "}, a metoda główna
 * skleja je w {@code StringBuilder} i obcina ostatnie dwa znaki przez {@code setLength}.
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
        StringBuilder problems = new StringBuilder();
        problems.append(checkCarrier(manifest.carrier()));
        problems.append(checkParcels(manifest.parcels()));
        problems.append(checkPickup(manifest.pickupDate()));
        if (problems.length() == 0) {
            return "VALID";
        }
        problems.setLength(problems.length() - 2); // obcięcie ostatniego "; "
        return "INVALID: " + problems;
    }

    String checkCarrier(String carrier) {
        if (carrier == null || carrier.isBlank()) {
            return "missing carrier; ";
        }
        if (!CARRIERS.contains(carrier)) {
            return "unknown carrier " + carrier + "; ";
        }
        return "";
    }

    String checkParcels(List<Parcel> parcels) {
        if (parcels.isEmpty()) {
            return "no parcels; ";
        }
        StringBuilder sb = new StringBuilder();
        for (Parcel p : parcels) {
            if (p.label() == null || p.label().isBlank()) {
                sb.append("parcel ").append(p.id()).append(": no label; ");
            }
            if (p.weightKg().compareTo(MAX_WEIGHT_KG) > 0) {
                sb.append("parcel ").append(p.id()).append(": overweight ").append(p.weightKg()).append(" kg; ");
            }
        }
        if (parcels.size() > MAX_PARCELS) {
            sb.append("too many parcels: ").append(parcels.size()).append("; ");
        }
        return sb.toString();
    }

    /** {@code LocalDate.parse} rzuca DateTimeParseException dla daty w złym formacie - walidacja nie zwraca wtedy wyniku. */
    String checkPickup(String pickupDate) {
        LocalDate date = LocalDate.parse(pickupDate);
        if (date.isBefore(LocalDate.now(clock))) {
            return "pickup date in the past; ";
        }
        return "";
    }
}
