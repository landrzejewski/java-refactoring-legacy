package pl.training.workshop.m6.s16_templatemethod.step1;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m6.s16_templatemethod.Sale;
import pl.training.workshop.shared.Money;

/**
 * Krok 1: te same metody co w {@link CsvSalesReport}, a {@code render} przepisany na
 * identyczny szkielet.
 *
 * <p>Oprócz Extract Method ({@code header}, {@code row}, {@code footer}) ten krok zawiera mały
 * Substitute Algorithm: sortowanie strumieniem zastąpiła kopia listy i {@code List.sort}, jak
 * w CSV. To bezpieczne, bo oba sposoby sortują stabilnie (przy równej godzinie zostaje kolejność
 * z wejścia) i nie zmieniają listy przekazanej przez klienta. Zmienne {@code sum} i
 * {@code count} dostały nazwy z CSV ({@code total}, {@code tickets}), a kolejność ich
 * sumowania nie wpływa na wynik.
 *
 * <p>Dlaczego tyle zachodu o identyczny tekst: Pull Up Method (krok 2) wolno zrobić tylko dla
 * metod, które są naprawdę takie same. Każda różnica, nawet w nazwie zmiennej, to pytanie,
 * czy jest przypadkowa, czy celowa.
 */
public final class HtmlSalesReport {
    public String render(List<Sale> sales) {
        List<Sale> sorted = new ArrayList<>(sales);
        sorted.sort(Comparator.comparing(Sale::time));
        StringBuilder text = new StringBuilder(header());
        int tickets = 0;
        Money total = Money.ZERO;
        for (Sale sale : sorted) {
            text.append(row(sale));
            tickets += sale.tickets();
            total = total.plus(sale.amount());
        }
        return text.append(footer(tickets, total)).toString();
    }

    private String header() {
        return "<table>\n<tr><th>Godzina</th><th>Film</th><th>Bilety</th><th>Kwota</th></tr>\n";
    }

    private String row(Sale sale) {
        // escapowanie należy do formatu, więc jest w row, nie w szkielecie
        String title = sale.title().replace("&", "&amp;").replace("<", "&lt;");
        return "<tr><td>" + sale.time() + "</td><td>" + title + "</td><td>" + sale.tickets()
                + "</td><td>" + sale.amount() + "</td></tr>\n";
    }

    private String footer(int tickets, Money total) {
        return "<tr><td colspan=\"2\">Suma</td><td>" + tickets + "</td><td>" + total + "</td></tr>\n"
                + "</table>\n";
    }
}
