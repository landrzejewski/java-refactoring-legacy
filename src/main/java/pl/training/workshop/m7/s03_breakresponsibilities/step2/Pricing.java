package pl.training.workshop.m7.s03_breakresponsibilities.step2;

import java.math.BigDecimal;

/**
 * Wynik wyceny: suma do zapłaty i liczba miejsc VIP (krok 2).
 *
 * Obiekt wyniku zamiast dwóch zmiennych: powiadomienie potrzebuje obu wartości,
 * a każda wartość ma jedno miejsce, w którym jest liczona (TicketPricer).
 */
record Pricing(BigDecimal total, int vipSeats) {
}
