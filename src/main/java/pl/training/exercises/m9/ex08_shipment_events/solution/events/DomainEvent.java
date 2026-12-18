package pl.training.exercises.m9.ex08_shipment_events.solution.events;

/** Zdarzenie zapisywane w skrzynce nadawczej. Identyfikator odróżnia ponowne dostarczenie od nowego faktu. */
public interface DomainEvent {
    String eventId();
}
