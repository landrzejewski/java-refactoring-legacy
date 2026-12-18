package pl.training.workshop.m7.s03_break_responsibilities;

import java.util.List;

/** Żądanie złożenia zamówienia ze sklepu internetowego. {@code couponCode} może być {@code null}. Nie zmieniaj. */
public record OrderRequest(String customerEmail, List<RequestLine> lines, String couponCode) {
}
