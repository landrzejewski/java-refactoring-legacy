package pl.training.workshop.m3.s02d_isp;

import java.math.BigDecimal;

/** Korekta faktury: nowa kwota i powód. Kontrakt sceny - nie zmieniaj. */
public record Correction(BigDecimal newAmount, String reason) {
}
