package pl.training.workshop.m6.s10_adapter;

/**
 * Adaptowany (Adaptee) nr 2: SDK operatora PayApi. Przyjmuje kwotę w ZŁOTYCH, odmowę zgłasza wyjątkiem
 * {@link PaymentDeclinedException}. Inne wyjątki oznaczają awarię techniczną. Kod dostawcy - nie możemy go zmienić.
 */
public interface PayApi {
    ChargeReceipt charge(ChargeRequest request);
}
