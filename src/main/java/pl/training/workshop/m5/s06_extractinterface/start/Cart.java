package pl.training.workshop.m5.s06_extractinterface.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s06: koszyk z biletami i przekąskami.
 *
 * Co jest nie tak: koszyk ma osobną listę i osobne {@code add(...)} dla każdego rodzaju pozycji,
 * a w {@code summary()} dwie kopie tej samej pętli i tego samego wzoru na VAT.
 *
 * Dlaczego to boli: nowy rodzaj pozycji (np. okulary 3D) to kolejna lista, kolejne przeciążenie
 * i kolejna kopia wzoru. Koszyk zależy od dwóch konkretnych klas, choć potrzebuje od nich niewiele.
 *
 * Gdzie patrzeć: które metody {@code Ticket} i {@code Snack} koszyk naprawdę wywołuje?
 */
public final class Cart {
    private final List<Ticket> tickets = new ArrayList<>();
    private final List<Snack> snacks = new ArrayList<>();

    public void add(Ticket ticket) {
        tickets.add(ticket);
    }

    public void add(Snack snack) {
        snacks.add(snack);
    }

    public String summary() {
        Money total = Money.ZERO;
        Money vat = Money.ZERO;
        for (Ticket ticket : tickets) {
            total = total.plus(ticket.price());
            BigDecimal rate = BigDecimal.valueOf(ticket.vatPercent());
            vat = vat.plus(new Money(ticket.price().amount().multiply(rate)
                    .divide(rate.add(BigDecimal.valueOf(100)), 2, RoundingMode.HALF_UP)));
        }
        // druga kopia pętli i wzoru na VAT, różni się tylko typem
        for (Snack snack : snacks) {
            total = total.plus(snack.price());
            BigDecimal rate = BigDecimal.valueOf(snack.vatPercent());
            vat = vat.plus(new Money(snack.price().amount().multiply(rate)
                    .divide(rate.add(BigDecimal.valueOf(100)), 2, RoundingMode.HALF_UP)));
        }
        return "Razem: " + total + ", VAT: " + vat;
    }
}
