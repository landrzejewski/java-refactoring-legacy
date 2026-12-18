package pl.training.workshop.m9.s07_aggregate.step3;

/** Pozycja zamówienia: identyfikator produktu i cena z chwili dodania - bez referencji do obiektu produktu. */
record OrderLine(ProductId productId, int quantity, Money price) {
    Money value() {
        return price.times(quantity);
    }
}
