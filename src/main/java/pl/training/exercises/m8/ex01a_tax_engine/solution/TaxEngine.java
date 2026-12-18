package pl.training.exercises.m8.ex01a_tax_engine.solution;

/**
 * Wartości przełącznika {@code tax.engine}. ELEMENT PRZEJŚCIOWY: właściciel - zespół Faktury;
 * usunąć razem z {@link LegacyTaxCalculator} po zamknięciu miesiąca rozliczeniowego na RULES bez korekt.
 */
enum TaxEngine {
    LEGACY, RULES
}
