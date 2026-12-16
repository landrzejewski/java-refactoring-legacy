/** Stabilny kontrakt sceny. deliverEvents uruchamia dostarczanie zdarzeń; w start i step1 nie ma czego dostarczać. */
export interface CinemaApi {
  book(email: string, amount: number): string;

  pay(bookingId: string): string;

  deliverEvents(): void;

  status(bookingId: string): string;

  points(email: string): number;

  mails(): readonly string[];

  cardCharges(): readonly string[];
}
