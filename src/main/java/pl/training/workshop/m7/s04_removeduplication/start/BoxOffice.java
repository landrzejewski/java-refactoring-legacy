package pl.training.workshop.m7.s04_removeduplication.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Start: kasa liczy sumę biletów z rabatem grupowym (10 i więcej biletów = -10%).
 *
 * Co jest nie tak: ta sama reguła biznesowa żyje też w WebShop, ale zapisana inaczej:
 * tu pętla, warunek "> 9", mnożenie przez 0.10 i zaokrąglenie HALF_UP, tam strumień,
 * warunek ">= 10", dzielenie x*10/100 i zaokrąglenie HALF_EVEN. Narzędzie do wykrywania
 * duplikatów tego nie znajdzie, bo tekst jest inny. To duplikacja wiedzy, nie tekstu.
 *
 * Dlaczego to boli: gdy finanse zmienią próg albo procent rabatu, trzeba pamiętać o dwóch
 * miejscach. Jeśli ktoś poprawi tylko jedno, kasa i sklep zaczną liczyć różnie.
 * Już dziś nie wiadomo, czy różne zaokrąglenie to celowa decyzja, czy przypadek.
 */
public final class BoxOffice {
    public BigDecimal total(List<BigDecimal> ticketPrices) {
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal price : ticketPrices) {
            sum = sum.add(price);
        }
        if (ticketPrices.size() > 9) { // ta sama reguła co w WebShop, inaczej zapisana
            BigDecimal discount = sum.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
            sum = sum.subtract(discount);
        }
        return sum.setScale(2, RoundingMode.HALF_UP);
    }
}
