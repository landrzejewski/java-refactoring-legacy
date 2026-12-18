package pl.training.workshop.m6.s18_collectingparameter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Stabilny kontrakt sceny: szkic rezerwacji do walidacji - e-mail, lista miejsc, początek seansu
 * i chwila sprawdzenia.
 *
 * <p>{@code now} jest polem, a nie wywołaniem zegara w walidatorze, żeby test mógł podać dowolną
 * chwilę (np. dokładnie początek seansu). Rekord leży poza {@code start} i {@code stepN}, więc
 * wszystkie warianty walidatora przyjmują ten sam typ.
 */
public record ReservationDraft(String email, List<String> seats,
                               LocalDateTime showStart, LocalDateTime now) {
}
