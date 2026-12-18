package pl.training.workshop.m8.s01a_branch_by_abstraction.step2;

/**
 * Wartości przełącznika {@code shipping.engine}. ELEMENT PRZEJŚCIOWY: właściciel - zespół Checkout;
 * usunąć razem z {@link LegacyShippingFee} po zamknięciu okna wycofania (dwa tygodnie na RULES bez zgłoszeń).
 */
enum ShippingEngine {
    LEGACY, RULES
}
