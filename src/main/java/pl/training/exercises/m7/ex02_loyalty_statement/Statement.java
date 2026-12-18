package pl.training.exercises.m7.ex02_loyalty_statement;

/**
 * Miesięczne zestawienie punktów: naliczone i wykorzystane w miesiącu, saldo na koniec miesiąca, punkty
 * wygasające w następnym miesiącu, poziom klubu i brakujące punkty do następnego poziomu. Nie zmieniaj.
 */
public record Statement(int earned, int redeemed, int balance, int expiringNextMonth, String tier, int pointsToNextTier) {
}
