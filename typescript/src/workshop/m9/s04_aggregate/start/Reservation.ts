import type { Screening } from './Screening.js';

/** Rezerwacja trzyma cały obiekt seansu, a seans listę rezerwacji: jeden wielki graf obiektów. */
export interface Reservation {
  readonly id: string;
  readonly screening: Screening;
  readonly customer: string;
  readonly seats: readonly string[];
}
