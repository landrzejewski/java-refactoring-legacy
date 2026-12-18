package pl.training.workshop.m9.s08_domain_events.step4.events;

/** Wiersz tabeli {@code outbox}: zdarzenie i znacznik dostarczenia. */
record OutboxEntry(DomainEvent event, boolean delivered) {
}
