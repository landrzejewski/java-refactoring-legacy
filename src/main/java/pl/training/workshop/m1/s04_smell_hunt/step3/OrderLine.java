package pl.training.workshop.m1.s04_smell_hunt.step3;

/** Pozycja zamówienia - obiekt parametru zamiast zlepku danych {@code String[] skus} + {@code int[] qty}. */
public record OrderLine(String sku, int qty) {
}
