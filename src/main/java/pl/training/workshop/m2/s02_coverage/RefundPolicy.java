package pl.training.workshop.m2.s02_coverage;

import pl.training.workshop.shared.Money;

/** Kontrakt: ile oddajemy za bilety anulowane na podaną liczbę godzin przed seansem. */
@FunctionalInterface
public interface RefundPolicy {
    Money refund(int hoursBefore, Money paid);
}
