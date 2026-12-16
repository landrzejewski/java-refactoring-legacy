import { Money } from '../../../shared/Money.js';
import type { CinemaApi } from '../CinemaApi.js';
import { Repertoire } from './repertoire/Repertoire.js';
import { Sales } from './sales/Sales.js';
import { Settlements } from './settlement/Settlements.js';

/**
 * Krok 3 (rozwiązanie): tabelę zna tylko repertuar, jej właściciel. Pozostałe konteksty dostają od niego
 * opublikowany ScreeningDetails i tłumaczą go na swój język we własnej warstwie antykorupcyjnej.
 */
export class CinemaApp implements CinemaApi {
  private readonly repertoire = new Repertoire();
  private readonly sales = new Sales(this.repertoire);
  private readonly settlements = new Settlements(this.repertoire);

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
