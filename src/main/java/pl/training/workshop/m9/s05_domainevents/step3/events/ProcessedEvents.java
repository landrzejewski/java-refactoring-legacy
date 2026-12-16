package pl.training.workshop.m9.s05_domainevents.step3.events;

import java.util.HashSet;
import java.util.Set;

/**
 * Pamięć odbiorcy: identyfikatory zdarzeń, które już obsłużył. W bazie to tabela odbiorcy
 * zapisywana w tej samej transakcji co skutek zdarzenia.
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
