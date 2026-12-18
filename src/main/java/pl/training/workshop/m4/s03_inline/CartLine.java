package pl.training.workshop.m4.s03_inline;

/** Linia koszyka. Uwaga: {@code productId()} zwraca {@code int}, nie {@code Integer}. Kontrakt - nie zmieniaj. */
public record CartLine(int productId, int quantity) {
}
