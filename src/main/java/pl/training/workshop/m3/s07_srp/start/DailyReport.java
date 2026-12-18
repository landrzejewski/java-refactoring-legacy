package pl.training.workshop.m3.s07_srp.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import pl.training.workshop.m3.s07_srp.Sale;

/**
 * Start: raport dzienny dla dwóch aktorów naraz. Księgowość potrzebuje przychodu brutto i netto
 * według stawek VAT (8% bilety, 23% bar). Marketing potrzebuje hitu dnia i liczby sprzedanych
 * biletów. Obie części siedzą w jednej metodzie {@link #render} i korzystają ze wspólnego helpera
 * {@code revenue}.
 * <p>Dlaczego to boli: marketing poprosi "hit dnia licz bez baru". Programista poprawi
 * {@code revenue}, testy rankingu przejdą, a "Razem brutto" w części księgowej po cichu zmieni się
 * bez wiedzy księgowości. Do tego zgłoszenia obu działów zmieniają ten sam plik.
 * <p>Gdzie patrzeć: komentarze w {@code render} już nazywają aktorów. Sprawdź, kto korzysta z
 * {@code revenue} i dla kogo.
 */
public final class DailyReport {
    public String render(List<Sale> sales) {
        StringBuilder out = new StringBuilder();
        // księgowość
        BigDecimal tickets = new BigDecimal("0.00");
        BigDecimal bar = new BigDecimal("0.00");
        for (Sale sale : sales) {
            tickets = tickets.add(sale.ticketRevenue());
            bar = bar.add(sale.barRevenue());
        }
        out.append("KSIEGOWOSC\n");
        out.append("Bilety brutto ").append(tickets)
                .append(", netto ").append(net(tickets, 8)).append('\n');
        out.append("Bar brutto ").append(bar).append(", netto ").append(net(bar, 23)).append('\n');
        BigDecimal total = new BigDecimal("0.00");
        for (Sale sale : sales) {
            total = total.add(revenue(sale));
        }
        out.append("Razem brutto ").append(total).append('\n');
        // marketing
        out.append("MARKETING\n");
        Map<String, BigDecimal> byTitle = new TreeMap<>();
        int sold = 0;
        for (Sale sale : sales) {
            byTitle.merge(sale.title(), revenue(sale), BigDecimal::add);
            sold += sale.tickets();
        }
        String hit = "brak";
        BigDecimal best = BigDecimal.ZERO;
        for (Map.Entry<String, BigDecimal> entry : byTitle.entrySet()) {
            if (entry.getValue().compareTo(best) > 0) {
                hit = entry.getKey() + " (" + entry.getValue() + ")";
                best = entry.getValue();
            }
        }
        out.append("Hit dnia: ").append(hit).append('\n');
        out.append("Sprzedanych biletow: ").append(sold).append('\n');
        return out.toString();
    }

    // wspólny helper dwóch aktorów: zmiana "dla marketingu" zmienia też kwoty księgowości
    private BigDecimal revenue(Sale sale) {
        return sale.ticketRevenue().add(sale.barRevenue());
    }

    private BigDecimal net(BigDecimal gross, int vatPercent) {
        return gross.multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(100 + vatPercent), 2, RoundingMode.HALF_UP);
    }
}
