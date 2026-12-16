import type { Sale } from './Sale.js';

export class SaleRepository {
  private readonly rows: Sale[] = [];

  add(sale: Sale): void {
    this.rows.push(sale);
  }
}
