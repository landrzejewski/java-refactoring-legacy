package pl.training.workshop.m9.s07_aggregate.step1;

/** Pozycja zamówienia. Trzyma cały obiekt produktu - razem z jego stanem magazynowym. */
record OrderLine(Product product, int quantity, Money price) {
    Money value() {
        return price.times(quantity);
    }
}
