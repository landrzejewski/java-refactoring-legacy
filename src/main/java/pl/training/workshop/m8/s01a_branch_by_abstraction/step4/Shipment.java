package pl.training.workshop.m8.s01a_branch_by_abstraction.step4;

import java.math.BigDecimal;

/**
 * Dane, których potrzebuje każdy cennik dostawy, zapisane w typach docelowych: wartość towarów jako
 * {@link BigDecimal}, waga w całych gramach. Nie ma tu {@code double} starego kodu.
 */
record Shipment(BigDecimal goodsValue, int weightGrams, boolean express) {
}
