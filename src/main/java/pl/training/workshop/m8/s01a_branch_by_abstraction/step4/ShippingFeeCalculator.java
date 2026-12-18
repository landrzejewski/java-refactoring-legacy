package pl.training.workshop.m8.s01a_branch_by_abstraction.step4;

import java.math.BigDecimal;

/**
 * Abstrakcja przed wymienianym komponentem (Branch by Abstraction, krok 1). Zaprojektowana w typach, których
 * system ma używać docelowo: interfejs zapisany w {@code double} przeniósłby problemy starego kodu do nowej
 * implementacji.
 */
interface ShippingFeeCalculator {
    BigDecimal feeFor(Shipment shipment);
}
