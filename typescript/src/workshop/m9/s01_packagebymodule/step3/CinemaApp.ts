import type { CinemaApi } from '../CinemaApi.js';
import { Loyalty } from './loyalty/index.js';
import { Repertoire } from './repertoire/index.js';
import { Sales } from './sales/index.js';

/**
 * Krok 3 (rozwiązanie): repozytoria i wewnętrzne typy leżą w podkatalogach internal, a moduł sam tworzy swoje
 * wnętrze. Na zewnątrz widać tylko to, co eksportuje index.ts modułu.
 *
 * Kompilator TypeScriptu nie zna widoczności pakietowej, więc granicy pilnuje test architektury (ModuleMap).
 * W produkcji robi to reguła lintera (np. import/no-restricted-paths w eslint), dependency-cruiser albo
 * osobne paczki z polem "exports" w package.json.
 */
export class CinemaApp implements CinemaApi {
  private readonly repertoireModule = new Repertoire();
  private readonly loyalty = new Loyalty();
  private readonly sales = new Sales(this.repertoireModule, this.loyalty);

  repertoire(): string {
    return this.repertoireModule.listing();
  }

  sell(screeningId: string, email: string, tickets: number): string {
    return this.sales.sell(screeningId, email, tickets);
  }

  points(email: string): number {
    return this.loyalty.points(email);
  }
}
