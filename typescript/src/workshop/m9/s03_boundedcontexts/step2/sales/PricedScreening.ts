import { Money } from '../../../../shared/Money.js';

/** Seans w języku sprzedaży: ma cenę, próg miejsc VIP i dopłatę za wydarzenie. */
export class PricedScreening {
  constructor(
    readonly basePrice: Money,
    readonly vipFromRow: number,
    readonly eventSurcharge: Money,
  ) {}

  priceFor(seatRow: number): Money {
    const price = seatRow >= this.vipFromRow ? this.basePrice.plus(Money.of('10.00')) : this.basePrice;
    return price.plus(this.eventSurcharge);
  }
}
