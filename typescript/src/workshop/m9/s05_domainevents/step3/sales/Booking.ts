/** Rezerwacja sprzedaży. */
export class Booking {
  status = 'NEW';

  constructor(readonly id: string, readonly email: string, readonly amount: number) {}
}
