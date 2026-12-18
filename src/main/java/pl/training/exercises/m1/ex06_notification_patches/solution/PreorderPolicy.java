package pl.training.exercises.m1.ex06_notification_patches.solution;

import java.util.Optional;

/**
 * Reguła przedsprzedaży - właściciel: zespół katalogu. Przeniesiona z SMS-a (Move Function). Push nadal jej
 * nie stosuje - to rozjazd utrwalony testem {@code pushIgnoresPreorder}, do decyzji właściciela.
 */
final class PreorderPolicy {

    /** Treść dla zamówienia w przedsprzedaży; pusta dla zwykłego zamówienia. */
    Optional<String> message(String orderId, boolean english) {
        if (!orderId.startsWith("PRE")) {
            return Optional.empty();
        }
        return Optional.of(english ? "Pre-order " + orderId + ": we will ship on release day"
                : "Przedsprzedaż " + orderId + ": wyślemy w dniu premiery");
    }
}
