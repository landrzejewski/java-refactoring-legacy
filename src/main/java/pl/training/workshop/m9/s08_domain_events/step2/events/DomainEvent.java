package pl.training.workshop.m9.s08_domain_events.step2.events;

/** Zdarzenie zapisywane w skrzynce nadawczej. Identyfikator odróżnia ponowne dostarczenie od nowego faktu. */
public interface DomainEvent {
    String eventId();
}
