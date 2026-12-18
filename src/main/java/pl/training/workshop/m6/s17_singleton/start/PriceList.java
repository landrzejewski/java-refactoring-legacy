package pl.training.workshop.m6.s17_singleton.start;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import pl.training.workshop.shared.Money;

/**
 * Start: cennik cen bazowych formatów, parsowany z tekstu taryfy w konstruktorze.
 *
 * <p>Obserwacja: po zbudowaniu obiekt się nie zmienia (jest tylko {@link #basePrice}), więc
 * każde dwie instancje są równoważne - zwracają te same ceny. Mimo to {@link TicketDesk} tworzy
 * nową instancję i parsuje taryfę przy każdej wycenie. Tu parsowanie jest tanie, ale w
 * prawdziwym systemie taryfa przychodzi z pliku albo bazy.
 *
 * <p>Licznik {@link #created()} to <b>przyrząd pomiarowy</b>, nie logika biznesowa. Pokazuje,
 * ile cenników powstaje ({@code S17SolutionTest.startCreatesAPriceListForEveryQuote}). Decyzję
 * o ograniczeniu liczby instancji podejmuje się dopiero po pomiarze. Sam licznik instancji nie
 * mówi jeszcze, ile to kosztuje - to sprawdza profiler.
 *
 * <p>Pytania do zadania: czy wszystkie instancje są naprawdę równoważne? Kto powinien
 * decydować, ile ich powstaje - sam cennik czy kod, który go używa?
 */
public final class PriceList {
    private static final String TARIFF = "2D=25.00;3D=32.00;IMAX=40.00";
    private static final AtomicInteger CREATED = new AtomicInteger();

    // mapa zapisywana tylko w konstruktorze - z zewnątrz obiekt jest niezmienny
    private final Map<String, Money> prices = new HashMap<>();

    public PriceList() {
        for (String entry : TARIFF.split(";")) {
            String[] pair = entry.split("=");
            prices.put(pair[0], Money.of(pair[1]));
        }
        CREATED.incrementAndGet(); // pomiar: każda instancja to jedno parsowanie taryfy
    }

    public static int created() {
        return CREATED.get();
    }

    public Money basePrice(String format) {
        Money price = prices.get(format);
        if (price == null) {
            throw new IllegalArgumentException("unknown format: " + format);
        }
        return price;
    }
}
