package pl.training.workshop.m1.s05_metrics;

import java.math.BigDecimal;
import java.util.List;

/** Zamówienie ze slajdu 1.5 („Złożoność cyklomatyczna”). Typ wspólny dla wszystkich wariantów sceny. */
public record Order(BigDecimal total, boolean online, List<OrderLine> lines) {

    public boolean isOnline() {
        return online;
    }
}
