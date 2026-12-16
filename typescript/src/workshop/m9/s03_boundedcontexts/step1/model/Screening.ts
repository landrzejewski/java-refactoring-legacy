import type { ScreeningRow } from '../../ScreeningRow.js';

/** Wspólny model bez reguł: cena i stawka dystrybutora mieszkają już w modułach, które ich używają. */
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

  get vipFromRow(): number {
    return this.row.vipFromRow;
  }

  get distributor(): string {
    return this.row.distributor;
  }

  get week(): number {
    return this.row.week;
  }

  /** Repertuar: pokaz z gościem. Sprzedaż: dopłata 5 zł. Rozliczenia: stała stawka 50%. */
  get isSpecial(): boolean {
    return this.row.special;
  }
}
