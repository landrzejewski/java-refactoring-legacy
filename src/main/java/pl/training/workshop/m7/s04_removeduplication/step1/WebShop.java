package pl.training.workshop.m7.s04_removeduplication.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Krok 1: ujednolicenie zapisu sklepu do postaci kasy, bez zmiany wyników.
 *
 * Co się zmieniło: strumień zastąpiła pętla, dzielenie x*10/100 mnożenie przez 0.10
 * z setScale, nazwy i stałe są takie jak w BoxOffice. Oba zapisy dają tę samą wartość,
 * bo mnożenie BigDecimal przez 0.10 jest dokładne, a zaokrąglamy tym samym trybem.
 *
 * Co to daje: po tym kroku obie klasy różnią się tylko tym, co naprawdę jest różne:
 * opłatą 2.00 za bilet (celowa różnica kanału) i trybem zaokrąglenia rabatu (status nieznany).
 * Tę drugą różnicę musi rozstrzygnąć właściciel reguły, nie programista.
 */
public final class WebShop {
    private static final int GROUP_SIZE = 10;
    private static final BigDecimal GROUP_DISCOUNT = new BigDecimal("0.10");
    private static final BigDecimal FEE = new BigDecimal("2.00");

    public BigDecimal total(List<BigDecimal> ticketPrices) {
        BigDecimal tickets = BigDecimal.ZERO;
        for (BigDecimal price : ticketPrices) {
            tickets = tickets.add(price);
        }
        if (ticketPrices.size() >= GROUP_SIZE) {
            BigDecimal discount = tickets.multiply(GROUP_DISCOUNT).setScale(2, RoundingMode.HALF_EVEN); // jedyna różnica
            tickets = tickets.subtract(discount);
        }
        BigDecimal fees = FEE.multiply(BigDecimal.valueOf(ticketPrices.size()));
        return tickets.add(fees).setScale(2, RoundingMode.HALF_UP);
    }
}
