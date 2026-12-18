package pl.training.workshop.m7.s02_method_object;

import java.util.List;

/** Zamówienie do wyceny. {@code couponPercent} to rabat z kuponu w procentach (0 - brak kuponu). Nie zmieniaj. */
public record Order(String id, List<Line> lines, int couponPercent) {
}
