package pl.training.workshop.m8.s07_adr.step1.pricing;

/**
 * Krok 1: wynik cennika niesie informację o rabacie - zamiast efektu ubocznego mamy daną.
 * O tym, co z tą informacją zrobić (mail, SMS, nic), decyduje warstwa aplikacji.
 */
public record Quote(double total, boolean groupDiscount) {
}
