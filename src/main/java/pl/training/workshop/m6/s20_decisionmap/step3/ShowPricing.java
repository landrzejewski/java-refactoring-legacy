package pl.training.workshop.m6.s20_decisionmap.step3;

import java.time.DayOfWeek;

import pl.training.workshop.shared.Money;

/**
 * Krok 3 (alternatywa dla kroku 2, budowana od kroku 1): Replace Type Code with Class i Move
 * Function - wiedza o cenie należy do {@link Format}.
 *
 * <p>Co się zmieniło względem kroku 1: {@code basePrice} zamieniło się w dane stałych enuma, a
 * {@code adjustForDay} przeniosło się do {@code Format.priceOn}. W tej ścieżce nie ma
 * {@code DayPolicy} ani {@code DayPolicies} - punktem wyjścia jest krok 1, nie krok 2.
 *
 * <p>Różnica poza kontraktem: dla {@code format == null} start rzucał
 * {@code NullPointerException}, a {@code Format.of} rzuca {@code IllegalArgumentException}
 * z komunikatem {@code unknown format: null}. Format jest wymagany, więc to akceptujemy.
 *
 * <p>Kiedy to przesada: przy trzech formatach, które nie przybywają, enum z zachowaniem nie daje
 * nic ponad krok 1. Reguła zależna od obu osi naraz łamie założenie niezależności - wtedy
 * zwykła tabela (np. mapa format x rodzaj dnia) bywa czytelniejsza niż każdy wzorzec.
 */
public final class ShowPricing {
    public Money price(DayOfWeek day, String format) {
        return Format.of(format).priceOn(day);
    }
}
