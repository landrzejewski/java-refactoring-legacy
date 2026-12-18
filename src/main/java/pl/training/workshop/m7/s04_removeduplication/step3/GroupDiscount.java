package pl.training.workshop.m7.s04_removeduplication.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Krok 3: jedyne miejsce reguły "10 i więcej biletów = -10%, rabat zaokrąglany HALF_UP".
 *
 * Powstała przez Extract Method w obu klasach i przeniesienie do nowej klasy (Move Method).
 * Łączymy dopiero teraz, bo po kroku 2 oba zapisy są identyczne, więc połączenie nie zmienia
 * żadnego wyniku. Zmiana progu albo procentu rabatu to od teraz jedna linia.
 */
final class GroupDiscount {
    private static final int GROUP_SIZE = 10;
    private static final BigDecimal GROUP_DISCOUNT = new BigDecimal("0.10");

    private GroupDiscount() {
    }

    static BigDecimal ticketsTotal(List<BigDecimal> ticketPrices) {
        BigDecimal tickets = BigDecimal.ZERO;
        for (BigDecimal price : ticketPrices) {
            tickets = tickets.add(price);
        }
        if (ticketPrices.size() >= GROUP_SIZE) {
            BigDecimal discount = tickets.multiply(GROUP_DISCOUNT).setScale(2, RoundingMode.HALF_UP);
            tickets = tickets.subtract(discount);
        }
        return tickets;
    }
}
