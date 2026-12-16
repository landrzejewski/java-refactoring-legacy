import type { Money } from '../../../../shared/Money.js';

/** Seans w języku rozliczeń: ma dystrybutora, tytuł z umowy i tydzień licencji. Nie wie nic o sali ani cenie. */
export class LicensedScreening {
  constructor(
    readonly distributor: string,
    readonly contractTitle: string,
    readonly week: number,
    readonly flatRate: boolean,
  ) {}

  distributorShare(revenue: Money): Money {
    return revenue.percent(this.sharePercent());
  }

  private sharePercent(): number {
    if (this.flatRate || this.week === 1) {
      return 50;
    }
    return this.week === 2 ? 40 : 35;
  }
}
