package pl.training.workshop.m6.s10_adapter.step1;

/**
 * Wynik płatności w języku sklepu. Odmowa jest zwykłym wynikiem z powodem - niezależnie od tego, czy dostawca
 * zgłosił ją statusem w XML, czy wyjątkiem. Awaria techniczna NIE jest odmową i nadal leci jako wyjątek.
 */
record PaymentResult(boolean accepted, String reason) {
    static PaymentResult approved() {
        return new PaymentResult(true, null);
    }

    static PaymentResult declined(String reason) {
        return new PaymentResult(false, reason);
    }
}
