package pl.training.exercises.m3.ex01_gympass;

import java.math.BigDecimal;

/**
 * Wycena karnetu - część kontraktu ćwiczenia. Nie zmieniaj tego typu: korzystają z niego testy.
 *
 * @param passPrice cena samego karnetu
 * @param fee       opłata dodatkowa: wpisowe przy sprzedaży albo opłata za przerwę przy przedłużeniu
 */
public record Quote(BigDecimal passPrice, BigDecimal fee) {

    public BigDecimal total() {
        return passPrice.add(fee);
    }
}
