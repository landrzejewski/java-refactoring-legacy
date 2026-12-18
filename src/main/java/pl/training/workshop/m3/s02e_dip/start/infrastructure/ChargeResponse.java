package pl.training.workshop.m3.s02e_dip.start.infrastructure;

/** Odpowiedź operatora płatności sparsowana z HTTP. Typ techniczny. */
public record ChargeResponse(boolean approved, String transactionId, String declineReason) {
}
