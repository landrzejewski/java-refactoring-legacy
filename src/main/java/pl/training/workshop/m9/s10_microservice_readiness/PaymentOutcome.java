package pl.training.workshop.m9.s10_microservice_readiness;

/** Wynik płatności widziany przez klienta sklepu: zamówienie opłacone i co się stało z punktami. */
public record PaymentOutcome(String orderId, AwardResult loyalty) {
}
