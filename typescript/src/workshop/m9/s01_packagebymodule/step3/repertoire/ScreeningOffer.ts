import type { Money } from '../../../../shared/Money.js';

/** To, co repertuar mówi innym modułom o seansie. Wewnętrzny Screening może się zmieniać niezależnie. */
export interface ScreeningOffer {
  readonly title: string;
  readonly price: Money;
  readonly freeSeats: number;
}
