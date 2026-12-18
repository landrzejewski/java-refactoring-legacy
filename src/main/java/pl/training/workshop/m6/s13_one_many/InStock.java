package pl.training.workshop.m6.s13_one_many;

/** Specyfikacja liść: produkt dostępny w magazynie. */
public record InStock() implements Spec {
    @Override
    public boolean isSatisfiedBy(Product product) {
        return product.available();
    }
}
