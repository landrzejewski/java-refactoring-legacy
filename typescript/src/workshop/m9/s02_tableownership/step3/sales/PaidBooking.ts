/** Opublikowany odczyt sprzedaży: tyle o opłaconej rezerwacji wolno wiedzieć innym modułom. */
export interface PaidBooking {
  readonly bookingId: string;
  readonly amount: number;
}
