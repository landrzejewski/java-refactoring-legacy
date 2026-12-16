import type { Loyalty } from '../loyalty/Loyalty.js';
import type { Repertoire } from '../repertoire/Repertoire.js';
import type { ScreeningOffer } from '../repertoire/ScreeningOffer.js';
import type { SaleRepository } from './SaleRepository.js';

/** Publiczne API sprzedaży. Zna sąsiadów tylko przez ich API. */
export class Sales {
  constructor(
    private readonly repertoire: Repertoire,
    private readonly loyalty: Loyalty,
    private readonly sales: SaleRepository,
  ) {}

  sell(screeningId: string, email: string, tickets: number): string {
    const offer: ScreeningOffer | undefined = this.repertoire.offer(screeningId);
    if (offer === undefined) {
      return `ERROR: no screening ${screeningId}`;
    }
    if (offer.freeSeats < tickets) {
      return `ERROR: only ${offer.freeSeats} seats left`;
    }
    this.repertoire.takeSeats(screeningId, tickets);
    let total = offer.price.times(tickets);
    if (tickets >= 10) {
      total = total.minus(total.percent(10));
    }
    this.sales.add({ screeningId, email, tickets, total });
    const earned = this.loyalty.award(email, total);
    return `SOLD ${offer.title} x${tickets} ${total.toString()}, points +${earned}`;
  }
}
