package pl.training.workshop.m6.s14_singleton.step3;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.workshop.m6.s14_singleton.TaxRates;

/**
 * Krok 3: konstruktor pakietowy - instancję tworzy {@code ShopAssembly}. {@link #getInstance()} zostaje już tylko dla starych konstruktorów.
 *
 * <p>Łączy dwie decyzje (slajd 6.14): jedna instancja (cykl życia) i globalny dostęp (sposób otrzymania).
 * Druga jest kosztowna: każdy, kto woła {@code getInstance()}, ma zależność niewidoczną w sygnaturze,
 * a testy dzielą stan rejestru, bo {@link #reload(Map)} zmienia go dla wszystkich.
 */
public class TaxRegistry implements TaxRates {
    private static final Map<String, BigDecimal> DEFAULT_RATES = Map.of(
            "BOOK", new BigDecimal("0.05"),
            "FOOD", new BigDecimal("0.08"),
            "ELECTRONICS", new BigDecimal("0.23"));

    private static TaxRegistry instance;

    // podmieniana w całości przy przeładowaniu; volatile: nowa tabela widoczna od razu dla wszystkich wątków
    private volatile Map<String, BigDecimal> rates = DEFAULT_RATES;

    /** Instancję tworzy korzeń kompozycji ({@code ShopAssembly}), nie klasy korzystające ze stawek. */
    TaxRegistry() {
    }

    /** Leniwa inicjalizacja bez synchronizacji: dwa wątki naraz mogą utworzyć dwie instancje. */
    public static TaxRegistry getInstance() {
        if (instance == null) {
            instance = new TaxRegistry();
        }
        return instance;
    }

    @Override
    public BigDecimal rateFor(String category) {
        BigDecimal rate = rates.get(category);
        if (rate == null) {
            throw new IllegalArgumentException("unknown tax category: " + category);
        }
        return rate;
    }

    /** Wołane przez panel administratora. Zastępuje całą tabelę: kategoria spoza nowej mapy przestaje istnieć. */
    public void reload(Map<String, BigDecimal> newRates) {
        rates = Map.copyOf(newRates);
    }
}
