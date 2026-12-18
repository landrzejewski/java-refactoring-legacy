package pl.training.exercises.m9.ex05_carrier_acl.solution;

import java.time.LocalDate;
import java.util.Optional;

/** Termin zwrotu: 14 dni od doręczenia w rozumieniu sklepu ({@link ShipmentStatus#isDelivered()}). */
class ReturnPolicy {
    Optional<LocalDate> deadline(TrackingUpdate update) {
        if (update != null && update.status().isDelivered()) {
            return Optional.of(update.date().plusDays(14));
        }
        return Optional.empty();
    }
}
