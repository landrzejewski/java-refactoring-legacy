package pl.training.workshop.m3.s01b_kiss;

import java.math.BigDecimal;

/**
 * Kontrakt sceny: opłaty i numer zwrotu. Nie zmieniaj.
 *
 * <ul>
 *   <li>Opłata za płatność kartą (umowa z operatorem płatności): 1.5% kwoty, co najmniej 0.50 zł.</li>
 *   <li>Opłata za zwrot towaru (regulamin sklepu): 1.5% kwoty, co najmniej 0.50 zł, najwyżej 9.99 zł.</li>
 *   <li>Numer zwrotu: {@code ZW-RRRR-NNNNNN}, rok od 2000 do 2099, numer różny od 000000, tylko cyfry ASCII.</li>
 * </ul>
 * Kwoty opłat zaokrągla się do grosza (HALF_UP).
 */
public interface PaymentFees {
    BigDecimal cardFee(BigDecimal amount);

    BigDecimal returnFee(BigDecimal amount);

    boolean isValidReturnNumber(String number);
}
