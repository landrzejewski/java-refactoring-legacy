import { Money } from '../../../shared/Money.js';
import type { CinemaApi } from '../CinemaApi.js';
import { Repertoire } from './repertoire/Repertoire.js';
import { Sales } from './sales/Sales.js';
import { Settlements } from './settlement/Settlements.js';

/** Start: trzy moduły korzystają z jednej klasy Screening, więc każda jej zmiana dotyczy wszystkich naraz. */
export class CinemaApp implements CinemaApi {
  private readonly repertoire = new Repertoire();
  private readonly sales = new Sales();
  private readonly settlements = new Settlements();

  poster(screeningId: string): string {
    return this.repertoire.poster(screeningId);
  }

  ticketPrice(screeningId: string, row: number): string {
    return this.sales.ticketPrice(screeningId, row);
  }

  settle(screeningId: string, revenue: string): string {
    return this.settlements.settle(screeningId, Money.of(revenue));
  }
}
