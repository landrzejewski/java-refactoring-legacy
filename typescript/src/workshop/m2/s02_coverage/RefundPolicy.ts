import type { Money } from '../../shared/Money.js';

/** Kontrakt: ile oddajemy za bilety anulowane na podaną liczbę godzin przed seansem. */
export interface RefundPolicy {
  refund(hoursBefore: number, paid: Money): Money;
}
