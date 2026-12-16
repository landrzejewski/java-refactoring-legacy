import type { Faults } from '../../Faults.js';
import type { Outbox } from '../sales/Outbox.js';
import type { TicketsPaid } from '../sales/TicketsPaid.js';
import type { EventBus } from './EventBus.js';

/**
 * Osobny proces, który przenosi zdarzenia ze skrzynki do odbiorców. Najpierw dostarcza, potem zapisuje,
 * że dostarczył, więc po awarii wyśle zdarzenie ponownie (dostarczenie co najmniej raz).
 */
export class OutboxRelay {
  constructor(
    private readonly outbox: Outbox,
    private readonly events: EventBus<TicketsPaid>,
    private readonly faults: Faults,
  ) {}

  /** Dostarcza zaległe zdarzenia po kolei. Pierwszy błąd przerywa pracę do następnego uruchomienia. */
  run(): void {
    for (let event = this.outbox.next(); event !== undefined; event = this.outbox.next()) {
      try {
        this.events.publish(event);
      } catch {
        return;
      }
      if (this.faults.crashesNow()) {
        return;
      }
      this.outbox.markDelivered(event);
    }
  }
}
