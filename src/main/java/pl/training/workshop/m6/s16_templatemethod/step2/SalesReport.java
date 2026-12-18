package pl.training.workshop.m6.s16_templatemethod.step2;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import pl.training.workshop.m6.s16_templatemethod.Sale;
import pl.training.workshop.shared.Money;

/**
 * Krok 2: Form Template Method - Extract Superclass, Pull Up Method dla {@code render} i
 * metody abstrakcyjne dla kroków zmiennych.
 *
 * <p>Role wzorca Metoda szablonowa (Template Method):
 * <ul>
 *   <li>{@link #render(List)} to <b>metoda szablonowa</b>: stała kolejność kroków (kopia i
 *       sortowanie, nagłówek, wiersze z sumowaniem, stopka). Jest {@code final}, więc podklasa
 *       nie może zmienić kolejności ani sposobu liczenia sumy.</li>
 *   <li>{@link #header()}, {@link #row(Sale)}, {@link #footer(int, Money)} to <b>operacje
 *       pierwotne</b> (kroki abstrakcyjne): każda podklasa musi je dostarczyć.</li>
 *   <li>Punktów zaczepienia (hooków, czyli kroków z domyślną implementacją) tu nie ma - nie były
 *       potrzebne, więc ich nie dodajemy.</li>
 * </ul>
 *
 * <p>Sterowanie jest odwrócone: to baza woła metody podklas, nie odwrotnie (zasada Hollywood:
 * "nie dzwoń do nas, my zadzwonimy do ciebie").
 *
 * <p>Koszt: dziedziczenie wiąże podklasy z bazą. Nowa metoda abstrakcyjna zmusza do zmiany
 * każdej podklasy, a wariant wybiera się raz, przy tworzeniu obiektu. Gdyby raport miał drugą,
 * niezależną oś zmienności (np. okres rozliczeniowy), lepsza byłaby Strategia dla każdej osi
 * zamiast podklasy dla każdej kombinacji.
 */
public abstract class SalesReport {
    public final String render(List<Sale> sales) {
        // kopia: raport nie może przestawić listy klienta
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

    // operacje pierwotne: protected, bo woła je tylko szkielet, a klient zna wyłącznie render
    protected abstract String header();

    protected abstract String row(Sale sale);

    protected abstract String footer(int tickets, Money total);
}
