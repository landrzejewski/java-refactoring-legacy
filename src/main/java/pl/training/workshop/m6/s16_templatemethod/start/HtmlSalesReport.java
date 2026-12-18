package pl.training.workshop.m6.s16_templatemethod.start;

import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m6.s16_templatemethod.Sale;
import pl.training.workshop.shared.Money;

/**
 * Start: dzienny raport sprzedaży jako tabela HTML.
 *
 * <p>Porównaj tę klasę linia po linii z {@link CsvSalesReport}. Kroki są te same i w tej samej
 * kolejności: posortuj po godzinie, nagłówek, wiersz za wierszem z sumowaniem, stopka. Duplikacja
 * nie rzuca się w oczy, bo kod jest zapisany inaczej: sortowanie strumieniem, inne nazwy
 * zmiennych, inna kolejność sumowania. To typowy obraz kodu skopiowanego i potem poprawianego
 * osobno.
 *
 * <p>Pytanie do zadania: które linie są naprawdę inne, a które tylko wyglądają inaczej?
 * Sortowanie strumieniem i {@code List.sort} dają ten sam wynik (oba są stabilne), a kolejność
 * dodawania {@code sum} i {@code count} nie ma znaczenia. Inne są tylko teksty HTML i
 * zabezpieczenie znaków {@code &} oraz {@code <} w tytule.
 */
public final class HtmlSalesReport {
    public String render(List<Sale> sales) {
        StringBuilder html = new StringBuilder();
        html.append("<table>\n<tr><th>Godzina</th><th>Film</th><th>Bilety</th><th>Kwota</th></tr>\n");
        Money sum = Money.ZERO;
        int count = 0;
        // ten sam krok co w CSV (kopia + sortowanie po godzinie), tylko zapisany strumieniem
        for (Sale sale : sales.stream().sorted(Comparator.comparing(Sale::time)).toList()) {
            String title = sale.title().replace("&", "&amp;").replace("<", "&lt;");
            html.append("<tr><td>").append(sale.time()).append("</td><td>").append(title)
                    .append("</td><td>").append(sale.tickets()).append("</td><td>").append(sale.amount())
                    .append("</td></tr>\n");
            sum = sum.plus(sale.amount());
            count += sale.tickets();
        }
        html.append("<tr><td colspan=\"2\">Suma</td><td>").append(count).append("</td><td>").append(sum)
                .append("</td></tr>\n</table>\n");
        return html.toString();
    }
}
