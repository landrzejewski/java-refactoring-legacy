/** Osobny agregat. O seansie wie tylko tyle, jaki ma identyfikator. */
export interface Reservation {
  readonly id: string;
  readonly screeningId: string;
  readonly customer: string;
  readonly seats: readonly string[];
}
