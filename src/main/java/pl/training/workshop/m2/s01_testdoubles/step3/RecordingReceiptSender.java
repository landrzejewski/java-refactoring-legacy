package pl.training.workshop.m2.s01_testdoubles.step3;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m2.s01_testdoubles.Ports.ReceiptSender;

/**
 * Spy: niczego nie wysyła, ale zapamiętuje, co miało zostać wysłane. Ocenia to test, a nie sam obiekt.
 *
 * <p>Różnica wobec mocka: spy nie zna oczekiwań i nigdy sam nie zgłasza błędu. Zbiera fakty
 * ({@link #sent()}), a test po operacji porównuje je z tym, czego się spodziewa.
 */
final class RecordingReceiptSender implements ReceiptSender {
    private final List<String> sent = new ArrayList<>();

    @Override
    public void send(String email, String text) {
        sent.add(email + ": " + text);
    }

    List<String> sent() {
        return List.copyOf(sent); // kopia, żeby test nie mógł zmienić zapisu spy
    }
}
