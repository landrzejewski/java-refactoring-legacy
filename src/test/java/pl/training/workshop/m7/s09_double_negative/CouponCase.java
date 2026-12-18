package pl.training.workshop.m7.s09_double_negative;

import java.time.LocalDate;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Jeden klient z jednym kuponem, widziany przez operacje, które istnieją w każdym wariancie sceny.
 * Podklasy testu składają go z klas swojego wariantu.
 */
record CouponCase(Predicate<LocalDate> canUse, Predicate<LocalDate> expiryNotice, Runnable suspend,
                  Supplier<String> legacyJson) {
}
