package pl.training.workshop.m7.s04_removeduplication.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Krok 2: świadoma zmiana kontraktu sklepu (osobny commit, NIE refaktoryzacja).
 *
 * Co się zmieniło: jedna linia - rabat zaokrąglamy HALF_UP, jak w kasie. Decyzję podjął
 * biznes po pytaniu "czy różnica jest celowa?". Dla koszyka z rabatem 23.125 sklep pokazuje
 * teraz 228.12 zamiast 228.13 (S04RoundingDecisionTest dokumentuje oba stany).
 *
 * Dlaczego osobny krok: gdyby zmiana trybu weszła razem z wydzieleniem wspólnej reguły,
 * nie dałoby się powiedzieć, czy inny wynik to skutek przeniesienia kodu, czy decyzji.
 * Na następny krok zostaje usunięcie duplikatu, który teraz jest już identyczny.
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
            BigDecimal discount = tickets.multiply(GROUP_DISCOUNT).setScale(2, RoundingMode.HALF_UP); // decyzja: jak w kasie
            tickets = tickets.subtract(discount);
        }
        BigDecimal fees = FEE.multiply(BigDecimal.valueOf(ticketPrices.size()));
        return tickets.add(fees).setScale(2, RoundingMode.HALF_UP);
    }
}
