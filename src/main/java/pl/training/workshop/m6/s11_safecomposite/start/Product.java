package pl.training.workshop.m6.s11_safecomposite.start;

import pl.training.workshop.shared.Money;

/**
 * Start: liść - pojedynczy produkt baru z ceną.
 *
 * <p>Klasa nie deklaruje {@code add}, ale go dziedziczy: wywołanie {@code product.add(...)}
 * kompiluje się i zawsze kończy wyjątkiem "cannot add to ...". Liść ma więc w swoim API
 * operację, której nigdy nie potrafi wykonać.
 */
public final class Product extends MenuComponent {
    private final String name;
    private final Money price;

    public Product(String name, String price) {
        this.name = name;
        this.price = Money.of(price);
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public Money price() {
        return price;
    }
}
