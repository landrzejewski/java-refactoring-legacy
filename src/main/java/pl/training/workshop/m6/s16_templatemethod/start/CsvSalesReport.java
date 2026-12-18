package pl.training.workshop.m6.s16_templatemethod.start;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m6.s16_templatemethod.Sale;
import pl.training.workshop.shared.Money;

/**
 * Start: dzienny raport sprzedaży w formacie CSV.
 *
 * <p>Zapach: {@code render} wykonuje cały algorytm raportu - kopiuje listę, sortuje po godzinie,
 * dopisuje nagłówek, wiersze, liczy bilety i kwotę, na końcu dopisuje stopkę z sumą. Ten sam
 * przebieg jest powtórzony w {@link HtmlSalesReport#render}, tylko zapisany innymi słowami
 * (strumień zamiast {@code sort}, {@code sum}/{@code count} zamiast {@code total}/{@code tickets}).
 * Różnią się naprawdę tylko trzy fragmenty: tekst nagłówka, format jednego wiersza
 * (z zabezpieczeniem znaków specjalnych) i tekst stopki.
 *
 * <p>Dlaczego to boli: zmiana reguły wspólnej dla obu raportów, np. "pomiń seanse bez sprzedaży"
 * albo "sortuj także po tytule", wymaga dwóch identycznych zmian w dwóch klasach. Kopie już
 * się rozjechały w zapisie, więc łatwo poprawić jedną i przeoczyć drugą.
 *
 * <p>Kontrakt, którego nie wolno zmienić przy refaktoryzacji: kolejność wierszy (po godzinie,
 * przy równej godzinie kolejność z wejścia), suma biletów i kwot, format liczb oraz to, że
 * tytuł z {@code ;} trafia w cudzysłów. Tytuł z cudzysłowem nie jest dziś podwajany (to nie jest
 * pełne CSV według RFC 4180) - takie zachowanie zostaje, bo zmieniamy strukturę, nie wynik.
 */
public final class CsvSalesReport {
    public String render(List<Sale> sales) {
        List<Sale> sorted = new ArrayList<>(sales);
        sorted.sort(Comparator.comparing(Sale::time));
        StringBuilder csv = new StringBuilder("godzina;film;bilety;kwota\n"); // różnica 1: nagłówek
        int tickets = 0;
        Money total = Money.ZERO;
        for (Sale sale : sorted) {
            // różnica 2: format wiersza i zabezpieczenie separatora w tytule
            String title = sale.title().contains(";") ? "\"" + sale.title() + "\"" : sale.title();
            csv.append(sale.time()).append(';').append(title).append(';')
                    .append(sale.tickets()).append(';').append(sale.amount()).append('\n');
            tickets += sale.tickets();
            total = total.plus(sale.amount());
        }
        // różnica 3: stopka z sumą
        csv.append("SUMA;;").append(tickets).append(';').append(total).append('\n');
        return csv.toString();
    }
}
