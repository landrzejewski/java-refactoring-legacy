package pl.training.exercises.m9.ex05_carrier_acl.start;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import pl.training.exercises.m9.ex05_carrier_acl.CarrierEvent;

/** Termin zwrotu: 14 dni od doręczenia. „Doręczenie” rozpoznawane po kodach przewoźnika - po raz drugi. */
class ReturnPolicy {
    private static final Set<String> DELIVERED_CODES = Set.of("DLV", "DLP");

    Optional<LocalDate> deadline(CarrierEvent event) {
        if (event != null && DELIVERED_CODES.contains(event.code())) {
            return Optional.of(event.date().plusDays(14));
        }
        return Optional.empty();
    }
}
