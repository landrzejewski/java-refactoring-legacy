package pl.training.workshop.m3.s02e_dip.step2.ordering;

/** Wynik obciążenia w języku reguł zamówienia. Należy do reguł, nie do klienta HTTP. */
public record PaymentResult(boolean approved, String transactionId, String declineReason) {
}
