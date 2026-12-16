import type { Sale } from '../model/Sale.js';
import type { Screening } from '../model/Screening.js';
import type { LoyaltyRepository } from '../repository/LoyaltyRepository.js';
import type { SaleRepository } from '../repository/SaleRepository.js';
import type { ScreeningRepository } from '../repository/ScreeningRepository.js';

/** Sprzedaż sama zmienia liczbę wolnych miejsc i sama nalicza punkty, bo każde repozytorium jest publiczne. */
export class SalesService {
  constructor(
    private readonly screenings: ScreeningRepository,
    private readonly sales: SaleRepository,
    private readonly loyalty: LoyaltyRepository,
  ) {}

  sell(screeningId: string, email: string, tickets: number): string {
    const screening: Screening | undefined = this.screenings.find(screeningId);
    if (screening === undefined) {
      return `ERROR: no screening ${screeningId}`;
    }
    if (screening.freeSeats < tickets) {
      return `ERROR: only ${screening.freeSeats} seats left`;
    }
    this.screenings.save(screening.withFreeSeats(screening.freeSeats - tickets));
    let total = screening.price.times(tickets);
    if (tickets >= 10) {
      total = total.minus(total.percent(10));
    }
    const sale: Sale = { screeningId, email, tickets, total };
    this.sales.add(sale);
    const earned = Math.trunc(total.amount.toNumber() / 10);
    this.loyalty.save(email, this.loyalty.find(email) + earned);
    return `SOLD ${screening.title} x${tickets} ${total.toString()}, points +${earned}`;
  }
}
