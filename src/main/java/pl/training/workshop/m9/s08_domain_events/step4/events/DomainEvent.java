package pl.training.workshop.m9.s08_domain_events.step4.events;

/** Zdarzenie zapisywane w skrzynce nadawczej. Identyfikator odróżnia ponowne dostarczenie od nowego faktu. */
public interface DomainEvent {
    String eventId();

    /** Agregat, którego dotyczy zdarzenie: zdarzenia jednego agregatu dostarczamy w kolejności powstania. */
    String aggregateId();
}
