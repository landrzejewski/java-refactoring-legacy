package pl.training.workshop.m5.s06_extractinterface.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.shared.Money;

/**
 * Krok 2 sceny s06: klient przechodzi na rolę.
 *
 * Co się zmieniło: jedna lista {@code List<Priceable>}, jedno {@code add(Priceable)} i jedna pętla.
 * Wynik bez zmian, bo VAT liczony jest dla każdej pozycji osobno, a suma nie zależy od kolejności.
 *
 * Kompromis: zmiana jest zgodna źródłowo ({@code cart.add(ticket)} dalej się kompiluje), ale nie binarnie.
 * Klient skompilowany wcześniej szuka metody {@code add(Ticket)}, której już nie ma. W bibliotece
 * zostawilibyśmy stare przeciążenie, które deleguje do nowej metody.
 */
public final class Cart {
    private final List<Priceable> items = new ArrayList<>();

    // zmienione w kroku 2: jedno add(...) dla każdej pozycji z rolą Priceable
    public void add(Priceable item) {
        items.add(item);
    }

    public String summary() {
        Money total = Money.ZERO;
        Money vat = Money.ZERO;
        for (Priceable item : items) {
            total = total.plus(item.price());
            BigDecimal rate = BigDecimal.valueOf(item.vatPercent());
            vat = vat.plus(new Money(item.price().amount().multiply(rate)
                    .divide(rate.add(BigDecimal.valueOf(100)), 2, RoundingMode.HALF_UP)));
        }
        return "Razem: " + total + ", VAT: " + vat;
    }
}
