package pl.training.workshop.m5.s06_extractinterface.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.shared.Money;

/**
 * Krok 3 sceny s06 (rozwiązanie): metoda domyślna {@code vatAmount()}.
 *
 * Co się zmieniło: wzór na VAT wydzielony z {@link Cart} (Extract Method) i przeniesiony tutaj jako
 * metoda {@code default}. Korzysta wyłącznie z {@code price()} i {@code vatPercent()}, czyli z operacji
 * kontraktu, więc jest poprawna dla każdej implementacji, także tych, które powstaną później.
 *
 * Dlaczego {@code default}: nowa metoda abstrakcyjna w opublikowanym interfejsie zepsułaby każdą
 * istniejącą implementację (błąd kompilacji, a w starych binariach {@code AbstractMethodError}).
 */
public interface Priceable {
    Money price();

    int vatPercent();

    /** Kwota VAT zawarta w cenie brutto: brutto * stawka / (100 + stawka). */
    // przeniesione w kroku 3 z Cart.summary(); używa tylko operacji kontraktu
    default Money vatAmount() {
        BigDecimal rate = BigDecimal.valueOf(vatPercent());
        return new Money(price().amount().multiply(rate)
                .divide(rate.add(BigDecimal.valueOf(100)), 2, RoundingMode.HALF_UP));
    }
}
