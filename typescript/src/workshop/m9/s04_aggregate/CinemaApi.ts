/** Stabilny kontrakt sceny: rezerwacja miejsc na jeden seans w dwóch kanałach sprzedaży. */
export interface CinemaApi {
  boxOffice(customer: string, seats: readonly string[]): string;

  web(customer: string, seats: readonly string[]): string;

  cancel(reservationId: string): string;

  takenSeats(): readonly string[];
}
