/** Zdarzenia sprzedaży dla innych modułów. Opisują fakty i zawierają wszystkie dane potrzebne odbiorcom. */
export type SalesEvent = BookingCreated | PaymentDeclined | TicketsPaid | BookingExpired | BookingCancelled;

export interface BookingCreated {
  readonly kind: 'BookingCreated';
  readonly bookingId: string;
  readonly email: string;
  readonly title: string;
  readonly seats: readonly string[];
  readonly total: number;
}

export interface PaymentDeclined {
  readonly kind: 'PaymentDeclined';
  readonly bookingId: string;
  readonly email: string;
}

export interface TicketsPaid {
  readonly kind: 'TicketsPaid';
  readonly bookingId: string;
  readonly email: string;
  readonly phone: string | null;
  readonly total: number;
  readonly ticketsSum: number;
}

export interface BookingExpired {
  readonly kind: 'BookingExpired';
  readonly bookingId: string;
  readonly email: string;
}

export interface BookingCancelled {
  readonly kind: 'BookingCancelled';
  readonly bookingId: string;
  readonly email: string;
  readonly refund: number;
  /** Wartość opłaconych biletów; 0, gdy rezerwacji nie opłacono. */
  readonly ticketsSum: number;
}
