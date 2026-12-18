package pl.training.workshop.m5.s02_push_down.step4;

import java.math.BigDecimal;

import pl.training.workshop.m5.s02_push_down.ProductView;

/**
 * Klasa bazowa produktu: tylko to, co ma sens dla KAŻDEGO produktu.
 *
 * <p>Krok 2: gwarancja przeniesiona w dół do {@code Electronics}. Krok 4: data przydatności przeniesiona w dół do
 * {@code FoodProduct}. Klient, który wołał te metody przez {@code Product}, przestałby się kompilować - dlatego
 * najpierw przełączyliśmy klientów na podklasę (kroki 1 i 3).
 */
public abstract class Product implements ProductView {
    private final String name;
    private final BigDecimal price;

    protected Product(String name, BigDecimal price) {
        this.name = name;
        this.price = price;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public BigDecimal price() {
        return price;
    }
}
