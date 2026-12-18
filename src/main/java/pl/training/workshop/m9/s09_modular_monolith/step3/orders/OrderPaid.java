package pl.training.workshop.m9.s09_modular_monolith.step3.orders;

/**
 * Zdarzenie modułu zamówień: zamówienie zostało opłacone. Niesie dane, których potrzebują odbiorcy, żeby nie
 * musieli pytać zamówień z powrotem. Jest częścią interfejsu modułu - zmienia się je z zachowaniem zgodności.
 */
public record OrderPaid(String orderId, String customerId, double total) {
}
