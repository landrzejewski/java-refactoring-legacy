import { Money } from '../../../../shared/Money.js';
import type { ScreeningRow } from '../../ScreeningRow.js';
import { ScreeningTable } from '../../ScreeningTable.js';
import { PricedScreening } from './PricedScreening.js';

export class Sales {
  ticketPrice(screeningId: string, row: number): string {
    return priced(ScreeningTable.find(screeningId)).priceFor(row).toString();
  }
}

/** Tłumaczenie wiersza na model sprzedaży. */
function priced(row: ScreeningRow): PricedScreening {
  return new PricedScreening(basePrice(row.format), row.vipFromRow,
    row.special ? Money.of('5.00') : Money.ZERO);
}

function basePrice(format: string): Money {
  switch (format) {
    case '2D':
      return Money.of('25.00');
    case '3D':
      return Money.of('32.00');
    default:
      return Money.of('40.00');
  }
}
