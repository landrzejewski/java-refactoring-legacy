package pl.training.workshop.m7.s04_removeduplication.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Start: sklep internetowy liczy sumę biletów z rabatem grupowym i opłatą 2.00 za bilet.
 *
 * Co jest nie tak: reguła rabatu grupowego jest tu drugi raz, zapisana inaczej niż
 * w BoxOffice (strumień, dzielenie przez 100, HALF_EVEN). Opłata rezerwacyjna to celowa
 * różnica kanału sprzedaży, ale tryb zaokrąglenia? Nikt tego nie zapisał.
 *
 * Gdzie patrzeć: koszyk 3 x 18.75 + 7 x 25.00 = 231.25 daje rabat 23.125, czyli wartość
 * dokładnie w połowie między groszami. Tylko dla takich kwot oba zaokrąglenia się różnią.
 */
public final class WebShop {
    private static final BigDecimal FEE = new BigDecimal("2.00");

    public BigDecimal total(List<BigDecimal> prices) {
        BigDecimal tickets = prices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (prices.size() >= 10) {
            tickets = tickets.subtract(tickets.multiply(BigDecimal.TEN)
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_EVEN)); // inny tryb niż w kasie
        }
        BigDecimal fees = FEE.multiply(BigDecimal.valueOf(prices.size()));
        return tickets.add(fees).setScale(2, RoundingMode.HALF_UP);
    }
}
