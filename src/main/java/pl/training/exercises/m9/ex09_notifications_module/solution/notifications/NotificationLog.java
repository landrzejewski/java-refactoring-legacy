package pl.training.exercises.m9.ex09_notifications_module.solution.notifications;

import java.util.ArrayList;
import java.util.List;

/** Tabela dziennika powiadomień - własność modułu powiadomień, ukryta przed resztą sklepu. */
class NotificationLog {
    private record Entry(String customerId, String channel, String recipient, String text) {
    }

    private final List<Entry> entries = new ArrayList<>();

    void add(String customerId, String channel, String recipient, String text) {
        entries.add(new Entry(customerId, channel, recipient, text));
    }

    List<String> historyOf(String customerId) {
        return entries.stream()
                .filter(entry -> entry.customerId().equals(customerId))
                .map(entry -> entry.channel() + " " + entry.recipient() + ": " + entry.text())
                .toList();
    }
}
