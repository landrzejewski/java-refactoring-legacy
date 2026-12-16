import type { Money } from '../../../../../shared/Money.js';

export class Screening {
  constructor(
    readonly id: string,
    readonly title: string,
    readonly price: Money,
    readonly freeSeats: number,
  ) {}

  withFreeSeats(seats: number): Screening {
    return new Screening(this.id, this.title, this.price, seats);
  }
}
