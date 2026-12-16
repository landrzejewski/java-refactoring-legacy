package pl.training.workshop.m2.s01_testdoubles.step2;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m2.s01_testdoubles.Ports.ReceiptSender;

/** Spy: niczego nie wysyła, ale zapamiętuje, co miało zostać wysłane. Ocenia to test, a nie sam obiekt. */
final class RecordingReceiptSender implements ReceiptSender {
    private final List<String> sent = new ArrayList<>();

    @Override
    public void send(String email, String text) {
        sent.add(email + ": " + text);
    }

    List<String> sent() {
        return List.copyOf(sent);
    }
}
