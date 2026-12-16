/** Stabilny kontrakt sceny: operacje widoczne dla kasjera i księgowości. */
export interface CinemaApi {
  book(email: string, amount: number): string;

  pay(bookingId: string): string;

  /** Zamienia 10 punktów na darmową rezerwację. */
  payWithPoints(bookingId: string): string;

  points(email: string): number;

  revenueReport(): string;
}
