package pl.training.workshop.m2.s02_coverage;

import pl.training.workshop.shared.Money;

/**
 * Kontrakt: ile oddajemy za bilety anulowane na podaną liczbę godzin przed seansem.
 *
 * <p>Reguła CineLegacy (ta sama co w {@code CinemaManager.cancel}): 24 godziny i więcej przed seansem
 * oddajemy całość, mniej niż 24 godziny połowę, po rozpoczęciu seansu (0 godzin i mniej) nic.
 * Od zwrotu potrącamy 3.00, ale zwrot nie może być ujemny. Ten interfejs implementuje kod produkcyjny
 * ({@link TracedRefundPolicy}) i każdy mutant ({@link Mutants}), więc zestaw testów działa na obu.
 */
@FunctionalInterface
public interface RefundPolicy {
    Money refund(int hoursBefore, Money paid);
}
