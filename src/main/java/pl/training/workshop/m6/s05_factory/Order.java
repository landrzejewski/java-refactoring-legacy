package pl.training.workshop.m6.s05_factory;

import java.util.List;

/** Zamówienie do zafakturowania. Wspólne dla wszystkich wariantów sceny. */
public record Order(String id, List<OrderLine> lines, boolean prepaid, boolean cancelled) {
}
