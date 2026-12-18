package pl.training.workshop.m6.s14_singleton.step4;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.workshop.m6.s14_singleton.TaxRates;

/**
 * Krok 4: zwykła klasa, bez globalnego punktu dostępu i statycznego pola instancji - testy przestały dzielić stan globalny.
 * Jedna instancja w sklepie nadal istnieje, ale o tym decyduje {@code ShopAssembly}.
 *
 * <p>Obiekt jest współdzielony przez wiele wątków, więc nadal musi być bezpieczny wątkowo: tabela stawek
 * jest niezmienna i podmieniana w całości przez pole {@code volatile}.
 */
public class TaxRegistry implements TaxRates {
    private static final Map<String, BigDecimal> DEFAULT_RATES = Map.of(
            "BOOK", new BigDecimal("0.05"),
            "FOOD", new BigDecimal("0.08"),
            "ELECTRONICS", new BigDecimal("0.23"));

    // podmieniana w całości przy przeładowaniu; volatile: nowa tabela widoczna od razu dla wszystkich wątków
    private volatile Map<String, BigDecimal> rates = DEFAULT_RATES;

    /** Instancję tworzy korzeń kompozycji ({@code ShopAssembly}), nie klasy korzystające ze stawek. */
    TaxRegistry() {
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
