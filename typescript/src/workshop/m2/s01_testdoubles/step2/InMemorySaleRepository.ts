import type { Sale, SaleRepository } from '../Ports.js';

/** Fake: prawdziwie działające, tylko uproszczone repozytorium. Test pyta je o stan. */
export class InMemorySaleRepository implements SaleRepository {
  private readonly sales = new Map<string, Sale>();

  save(sale: Sale): string {
    const id = `S${this.sales.size + 1}`;
    this.sales.set(id, sale);
    return id;
  }

  find(id: string): Sale | undefined {
    return this.sales.get(id);
  }
}
