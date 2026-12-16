import type { CinemaApi } from '../CinemaApi.js';
import { Loyalty } from './loyalty/Loyalty.js';
import { LoyaltyRepository } from './loyalty/LoyaltyRepository.js';
import { Repertoire } from './repertoire/Repertoire.js';
import { ScreeningRepository } from './repertoire/ScreeningRepository.js';
import { SaleRepository } from './sales/SaleRepository.js';
import { Sales } from './sales/Sales.js';

/**
 * Krok 2: każdy moduł ma jedną klasę wejściową (Repertoire, Sales, Loyalty). Sprzedaż prosi sąsiadów
 * o wykonanie operacji, zamiast zmieniać ich dane. Repozytoria są jednak nadal publiczne.
 */
export class CinemaApp implements CinemaApi {
  private readonly repertoireModule = new Repertoire(new ScreeningRepository());
  private readonly loyalty = new Loyalty(new LoyaltyRepository());
  private readonly sales = new Sales(this.repertoireModule, this.loyalty, new SaleRepository());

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
