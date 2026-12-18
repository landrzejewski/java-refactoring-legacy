package pl.training.workshop.m6.s13_one_many;

/** Specyfikacja liść: kolor produktu (bez rozróżniania wielkości liter, tak jak w starym katalogu). */
public record ColorIs(String color) implements Spec {
    @Override
    public boolean isSatisfiedBy(Product product) {
        return color.equalsIgnoreCase(product.color());
    }
}
