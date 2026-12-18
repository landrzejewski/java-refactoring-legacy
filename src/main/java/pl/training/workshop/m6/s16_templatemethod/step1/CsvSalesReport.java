package pl.training.workshop.m6.s16_templatemethod.step1;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m6.s16_templatemethod.Sale;
import pl.training.workshop.shared.Money;

/**
 * Krok 1: Extract Method na różnicach - pierwszy ruch Form Template Method.
 *
 * <p>Co się zmieniło względem start: trzy fragmenty, które różnią CSV od HTML, trafiły do
 * prywatnych metod {@link #header()}, {@link #row(Sale)} i {@link #footer(int, Money)}.
 * Zmienna {@code csv} nazywa się teraz {@code text}, bo szkielet nie powinien wiedzieć, jaki
 * format składa. {@code HtmlSalesReport} dostał metody o tych samych nazwach i sygnaturach.
 *
 * <p>Co zostało bez zmian: wynik co do znaku (pilnuje {@code S16EquivalenceTest}) i to, że obie
 * klasy są wciąż niezależne. Duplikacja nie zniknęła, ale stała się dosłowna: {@code render}
 * w obu klasach jest identyczny znak w znak. Dopiero taką kopię można bezpiecznie podciągnąć do
 * nadklasy - na tym polega cały sens tego kroku.
 *
 * <p>Na następny krok zostaje: wspólna nadklasa i jeden {@code render}.
 */
public final class CsvSalesReport {
    // szkielet: od tej linii do końca metody identyczny jak w HtmlSalesReport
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

    // trzy kroki zmienne - w kroku 2 staną się metodami abstrakcyjnymi nadklasy
    private String header() {
        return "godzina;film;bilety;kwota\n";
    }

    private String row(Sale sale) {
        String title = sale.title().contains(";") ? "\"" + sale.title() + "\"" : sale.title();
        return sale.time() + ";" + title + ";" + sale.tickets() + ";" + sale.amount() + "\n";
    }

    private String footer(int tickets, Money total) {
        return "SUMA;;" + tickets + ";" + total + "\n";
    }
}
