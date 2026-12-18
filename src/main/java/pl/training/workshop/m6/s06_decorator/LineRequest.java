package pl.training.workshop.m6.s06_decorator;

/** Pozycja z formularza zamówienia: produkt i zaznaczone dodatki. */
public record LineRequest(Product product, boolean giftWrap, boolean insured, boolean express) {
}
