package pl.training.workshop.m3.s12_cleanarchitecture;

import java.util.ArrayList;
import java.util.List;

/**
 * Świat zewnętrzny sceny (stabilny): kanał komunikatów (np. broker), komunikat to temat i treść.
 * <p>To mechanizm, a nie polityka. Jest taki sam w start i każdym kroku. Na końcu sceny zna go tylko
 * adapter {@code OutboxBookingNotifier} i composition root.
 */
public final class Outbox {
    private final List<String> messages = new ArrayList<>();

    public void publish(String topic, String payload) {
        messages.add(topic + ":" + payload);
    }

    public List<String> messages() {
        return List.copyOf(messages);
    }
}
