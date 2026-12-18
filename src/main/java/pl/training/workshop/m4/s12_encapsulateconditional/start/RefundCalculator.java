package pl.training.workshop.m4.s12_encapsulateconditional.start;

import java.time.LocalDateTime;

import pl.training.workshop.m4.s12_encapsulateconditional.Booking;
import pl.training.workshop.shared.Money;

/**
 * Start: kwota zwrotu za anulowaną rezerwację. Regulamin: pełny zwrot przy anulowaniu co najmniej
 * 24 godziny przed seansem, połowa później, nic od chwili startu, darmowe bilety bez zwrotu,
 * a od każdego zwrotu potrącenie 3.00 (nie poniżej zera).
 *
 * <p>Co boli: warunki pytają o implementację (porównanie napisu statusu, dodawanie godzin, prefiks
 * kodu promocji), a nie o regułę z regulaminu. Drugi if ma podwójne zaprzeczenie i ukrywa,
 * po której stronie granicy leży "dokładnie 24 godziny".
 *
 * <p>Na co patrzeć: które części warunku chronią inne (promo bywa null) i gdzie jest granica czasu.
 * Każde "uproszczenie" wyrażenia logicznego przy okazji może przesunąć granicę o jeden przypadek.
 */
public final class RefundCalculator {
    private static final Money CANCELLATION_FEE = Money.of("3.00");

    public Money refund(Booking b, LocalDateTime now) {
        Money amount = Money.ZERO;
        if (b.status().equals("PAID") && now.isBefore(b.screeningStart())
                && !(b.promo() != null && b.promo().startsWith("FREE"))) {
            if (!now.plusHours(24).isAfter(b.screeningStart())) {
                amount = b.tickets();
            } else {
                amount = b.tickets().percent(50);
            }
        }
        return amount.minus(CANCELLATION_FEE).max(Money.ZERO);
    }
}
