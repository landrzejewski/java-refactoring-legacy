package pl.training.workshop.m8.s01c_parallel_run;

import java.math.BigDecimal;

/**
 * Skutek uboczny zaplanowany przez rdzeń, wykonywany przez cienką powłokę. Rekordy są wartościami,
 * więc dwa plany da się porównać metodą {@code equals} (slajd 8.1, „Plan skutków w weryfikacji w cieniu”).
 */
public sealed interface Effect {

    record SaveQuote(String quoteId, BigDecimal total) implements Effect {
    }

    record SendEmail(String to, String subject, String body) implements Effect {
    }
}
