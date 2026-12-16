import { Money } from '../../../../shared/Money.js';
import { ScreeningTable } from '../../ScreeningTable.js';
import { Screening } from '../model/Screening.js';
import { PricedScreening } from './PricedScreening.js';

export class Sales {
  ticketPrice(screeningId: string, row: number): string {
    return priced(new Screening(ScreeningTable.find(screeningId))).priceFor(row).toString();
  }
}

/** Tłumaczenie wspólnego modelu na model sprzedaży. */
function priced(screening: Screening): PricedScreening {
  return new PricedScreening(basePrice(screening.format), screening.vipFromRow,
    screening.isSpecial ? Money.of('5.00') : Money.ZERO);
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
