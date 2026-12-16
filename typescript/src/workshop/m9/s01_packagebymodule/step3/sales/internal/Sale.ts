import type { Money } from '../../../../../shared/Money.js';

export interface Sale {
  readonly screeningId: string;
  readonly email: string;
  readonly tickets: number;
  readonly total: Money;
}
