package pl.training.workshop.m1.s02_feedback_loop;

/** Kontrakt sceny: przeliczenie zamówienia (odczyt z bazy, wyliczenie, zapis, mail). Nie zmieniaj go. */
public interface OrderProcessing {
    String process(String orderId);
}
