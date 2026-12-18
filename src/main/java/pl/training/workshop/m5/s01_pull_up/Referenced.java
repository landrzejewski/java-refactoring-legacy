package pl.training.workshop.m5.s01_pull_up;

/**
 * Kontrakt sceny: płatność z polem {@code reference}. Implementują go tylko {@code CardPayment} (numer transakcji
 * u operatora kart) i {@code TransferPayment} (tytuł przelewu) - ta sama nazwa i typ, inne znaczenie.
 * Nie zmieniaj go.
 */
public interface Referenced {
    String reference();
}
