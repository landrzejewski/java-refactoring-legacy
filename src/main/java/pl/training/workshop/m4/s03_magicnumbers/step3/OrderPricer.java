package pl.training.workshop.m4.s03_magicnumbers.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.workshop.m4.s03_magicnumbers.Order;
import pl.training.workshop.m4.s03_magicnumbers.Ticket;

/**
 * Krok 3 (rozwiązanie): Extract Constant dla stawek zniżek według typu biletu.
 *
 * <p>Co się zmieniło: każda kwota, stawka i próg w summary ma nazwę i jednego właściciela.
 * Zostały tylko liczby 2 i 3 w wyborze formatu (to kody typu, a nie pozycje cennika, i zajmuje się
 * nimi moduł 6) oraz skale zaokrągleń (2 i 0 miejsc po przecinku), które nie kryją żadnej decyzji.
 *
 * <p>Dlaczego stałe są prywatne: publiczne {@code static final int} albo String to stała czasu
 * kompilacji, którą kompilator wkleja do klas klienta. Po zmianie wartości klient bez rekompilacji
 * widziałby starą liczbę. Koszt i dalszy krok: piętnaście stałych pokazuje, że cennik to osobna
 * odpowiedzialność. W prawdziwym kinie ceny byłyby raczej konfiguracją albo danymi niż kodem.
 */
public final class OrderPricer {
    private static final BigDecimal BASE_PRICE_2D = new BigDecimal("25.00");
    private static final BigDecimal BASE_PRICE_3D = new BigDecimal("32.00");
    private static final BigDecimal BASE_PRICE_IMAX = new BigDecimal("40.00");
    private static final BigDecimal MORNING_REDUCTION = new BigDecimal("5.00");
    private static final BigDecimal VIP_SURCHARGE = new BigDecimal("10.00");
    private static final BigDecimal ONLINE_FEE_PER_TICKET = new BigDecimal("2.00");
    private static final BigDecimal STUDENT_DISCOUNT = new BigDecimal("0.25");
    private static final BigDecimal SENIOR_DISCOUNT = new BigDecimal("0.30");
    private static final BigDecimal CHILD_DISCOUNT = new BigDecimal("0.40");
    private static final BigDecimal NO_FEE = new BigDecimal("0.00");
    private static final int MORNING_ENDS_AT_HOUR = 12;
    private static final int VIP_FROM_ROW = 10;
    private static final int GROUP_MIN_TICKETS = 10; // ta sama wartość co VIP_FROM_ROW, ale inna decyzja
    private static final BigDecimal GROUP_PRICE_FACTOR = new BigDecimal("0.90");
    private static final BigDecimal AMOUNT_PER_LOYALTY_POINT = BigDecimal.TEN; // zł za punkt, nie "dziesięć"

    public String summary(Order o) {
        BigDecimal tickets = BigDecimal.ZERO;
        for (Ticket t : o.tickets()) {
            BigDecimal p = o.format() == 3 ? BASE_PRICE_IMAX
                    : o.format() == 2 ? BASE_PRICE_3D : BASE_PRICE_2D;
            if (t.type().equals("S")) {
                p = p.multiply(BigDecimal.ONE.subtract(STUDENT_DISCOUNT));
            } else if (t.type().equals("E")) {
                p = p.multiply(BigDecimal.ONE.subtract(SENIOR_DISCOUNT));
            } else if (t.type().equals("C")) {
                p = p.multiply(BigDecimal.ONE.subtract(CHILD_DISCOUNT));
            }
            if (o.start().getHour() < MORNING_ENDS_AT_HOUR) {
                p = p.subtract(MORNING_REDUCTION);
            }
            if (t.row() >= VIP_FROM_ROW) {
                p = p.add(VIP_SURCHARGE);
            }
            tickets = tickets.add(p);
        }
        if (o.tickets().size() >= GROUP_MIN_TICKETS) {
            tickets = tickets.multiply(GROUP_PRICE_FACTOR);
        }
        tickets = tickets.setScale(2, RoundingMode.HALF_UP);
        BigDecimal fee = o.online()
                ? ONLINE_FEE_PER_TICKET.multiply(BigDecimal.valueOf(o.tickets().size()))
                : NO_FEE;
        int points = tickets.divide(AMOUNT_PER_LOYALTY_POINT, 0, RoundingMode.DOWN).intValue();
        return "Bilety: " + tickets + ", oplata: " + fee + ", razem: " + tickets.add(fee)
                + ", punkty: " + points;
    }
}
