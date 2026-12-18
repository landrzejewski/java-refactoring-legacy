package pl.training.workshop.m4.s03_inline;

import java.time.LocalDateTime;

/** Jedno doręczenie kuriera. Reguła „spóźnione” ma nazwę w {@link #isLate()}. Kontrakt - nie zmieniaj. */
public record Delivery(LocalDateTime promisedAt, LocalDateTime deliveredAt) {
    public boolean isLate() {
        return deliveredAt.isAfter(promisedAt);
    }
}
