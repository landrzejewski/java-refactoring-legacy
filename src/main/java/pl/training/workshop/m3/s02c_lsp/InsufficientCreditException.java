package pl.training.workshop.m3.s02c_lsp;

import java.math.BigDecimal;

/** Odmowa wydania kwoty większej niż saldo środków. Kontrakt sceny - nie zmieniaj. */
public class InsufficientCreditException extends RuntimeException {
    public InsufficientCreditException(BigDecimal balance, BigDecimal requested) {
        super("insufficient credit: balance " + balance + ", requested " + requested);
    }
}
