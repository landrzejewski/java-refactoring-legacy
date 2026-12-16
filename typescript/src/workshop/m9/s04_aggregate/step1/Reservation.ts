import type { Screening } from './Screening.js';

export interface Reservation {
  readonly id: string;
  readonly screening: Screening;
  readonly customer: string;
  readonly seats: readonly string[];
}
