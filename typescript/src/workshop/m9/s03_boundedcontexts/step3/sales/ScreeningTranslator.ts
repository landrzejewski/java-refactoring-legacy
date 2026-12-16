import { Money } from '../../../../shared/Money.js';
import type { ScreeningDetails } from '../repertoire/ScreeningDetails.js';
import { PricedScreening } from './PricedScreening.js';

/** Warstwa antykorupcyjna sprzedaży: jedyne miejsce, które zna kształt danych repertuaru. */
export class ScreeningTranslator {
  private constructor() {}

  static toPriced(details: ScreeningDetails): PricedScreening {
    return new PricedScreening(basePrice(details.format), details.vipFromRow,
      details.guestVisit ? Money.of('5.00') : Money.ZERO);
  }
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
