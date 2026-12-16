import type { Reservation } from './Reservation.js';

/** Worek na dane: oddaje swoje żywe kolekcje, więc reguł o miejscach musi pilnować każdy, kto go używa. */
export class Screening {
  readonly rows = 3;
  readonly seatsPerRow = 4;
  readonly taken = new Set<string>();
  readonly reservations: Reservation[] = [];
}
