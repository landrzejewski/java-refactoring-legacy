import type { Row } from '../../Database.js';
import type { Schema } from '../Schema.js';

/** Jedyny moduł, który zna tabelę loyalty_points i reguły naliczania punktów. */
export class Loyalty {
  private static readonly FREE_TICKET = 10;

  constructor(private readonly schema: Schema) {}

  points(email: string): number {
    return this.account(email).number('points');
  }

  award(email: string, spent: number): void {
    this.account(email).set('points', this.points(email) + Math.trunc(spent / 10));
  }

  /** Pobiera punkty za darmowy bilet. Zwraca false i niczego nie zmienia, gdy jest ich za mało. */
  spendForFreeTicket(email: string): boolean {
    if (this.points(email) < Loyalty.FREE_TICKET) {
      return false;
    }
    this.account(email).set('points', this.points(email) - Loyalty.FREE_TICKET);
    return true;
  }

  private account(email: string): Row {
    return this.schema.table('loyalty_points').findOrCreate(email);
  }
}
