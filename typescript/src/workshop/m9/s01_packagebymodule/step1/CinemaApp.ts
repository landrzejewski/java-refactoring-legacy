import type { CinemaApi } from '../CinemaApi.js';
import { LoyaltyRepository } from './loyalty/LoyaltyRepository.js';
import { LoyaltyService } from './loyalty/LoyaltyService.js';
import { RepertoireService } from './repertoire/RepertoireService.js';
import { ScreeningRepository } from './repertoire/ScreeningRepository.js';
import { SaleRepository } from './sales/SaleRepository.js';
import { SalesService } from './sales/SalesService.js';

/**
 * Krok 1: te same klasy w katalogach nazwanych od obszarów biznesu (Move Class). Kod metod bez zmian.
 * Teraz widać prawdziwy problem: sprzedaż sięga do repozytoriów dwóch innych modułów.
 */
export class CinemaApp implements CinemaApi {
  private readonly repertoireService: RepertoireService;
  private readonly sales: SalesService;
  private readonly loyalty: LoyaltyService;

  constructor() {
    const screenings = new ScreeningRepository();
    const points = new LoyaltyRepository();
    this.repertoireService = new RepertoireService(screenings);
    this.sales = new SalesService(screenings, new SaleRepository(), points);
    this.loyalty = new LoyaltyService(points);
  }

  repertoire(): string {
    return this.repertoireService.listing();
  }

  sell(screeningId: string, email: string, tickets: number): string {
    return this.sales.sell(screeningId, email, tickets);
  }

  points(email: string): number {
    return this.loyalty.points(email);
  }
}
