package pl.training.workshop.m9.s05_domainevents.step3.events;

import java.util.HashSet;
import java.util.Set;

/**
 * Krok 3: pamięć odbiorcy (skrzynka odbiorcza, inbox): identyfikatory zdarzeń, które już obsłużył. W bazie to
 * tabela odbiorcy zapisywana w tej samej transakcji co skutek zdarzenia. Każdy odbiorca ma własną, bo każdy
 * może paść w innym miejscu.
 */
public final class ProcessedEvents {
    private final Set<String> ids = new HashSet<>();

    public boolean contains(String eventId) {
        return ids.contains(eventId);
    }

    public void add(String eventId) {
        ids.add(eventId);
    }
}
