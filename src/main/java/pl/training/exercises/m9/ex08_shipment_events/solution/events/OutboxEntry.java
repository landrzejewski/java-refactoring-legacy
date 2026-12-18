package pl.training.exercises.m9.ex08_shipment_events.solution.events;

/** Wiersz tabeli {@code outbox}. */
record OutboxEntry(DomainEvent event, boolean delivered) {
}
