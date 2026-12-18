package pl.training.workshop.m3.s02d_isp;

import java.math.BigDecimal;

/** Zamówienie do zafakturowania. Kontrakt sceny - nie zmieniaj. */
public record Order(String id, BigDecimal amount) {
}
