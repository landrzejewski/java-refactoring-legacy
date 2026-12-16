import { Money } from '../../../../shared/Money.js';
import type { ScreeningRow } from '../../ScreeningRow.js';

/**
 * Jeden wspólny model seansu dla całej firmy. Każdy dział dołożył tu swoje pola i metody,
 * a słowo "special" znaczy co innego dla repertuaru, sprzedaży i rozliczeń.
 */
export class Screening {
  constructor(private readonly row: ScreeningRow) {}

  get title(): string {
    return this.row.title;
  }

  get originalTitle(): string | undefined {
    return this.row.originalTitle;
  }

  get hall(): string {
    return this.row.hall;
  }

  get format(): string {
    return this.row.format;
  }

  get distributor(): string {
    return this.row.distributor;
  }

  /** Repertuar: pokaz z gościem. Sprzedaż: dopłata 5 zł. Rozliczenia: stała stawka 50%. */
  get isSpecial(): boolean {
    return this.row.special;
  }

  price(seatRow: number): Money {
    let price = this.basePrice();
    if (seatRow >= this.row.vipFromRow) {
      price = price.plus(Money.of('10.00'));
    }
    return this.isSpecial ? price.plus(Money.of('5.00')) : price;
  }

  distributorPercent(): number {
    if (this.isSpecial || this.row.week === 1) {
      return 50;
    }
    return this.row.week === 2 ? 40 : 35;
  }

  private basePrice(): Money {
    switch (this.row.format) {
      case '2D':
        return Money.of('25.00');
      case '3D':
        return Money.of('32.00');
      default:
        return Money.of('40.00');
    }
  }
}
