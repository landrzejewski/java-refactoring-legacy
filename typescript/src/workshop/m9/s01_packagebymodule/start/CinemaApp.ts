import type { CinemaApi } from '../CinemaApi.js';
import { LoyaltyRepository } from './repository/LoyaltyRepository.js';
import { SaleRepository } from './repository/SaleRepository.js';
import { ScreeningRepository } from './repository/ScreeningRepository.js';
import { LoyaltyService } from './service/LoyaltyService.js';
import { RepertoireService } from './service/RepertoireService.js';
import { SalesService } from './service/SalesService.js';

/**
 * Start: katalogi według warstw technicznych (model, repository, service). Widać, jakich technik używa
 * aplikacja, ale nie widać, co robi. Każda zmiana biznesowa dotyka wszystkich trzech katalogów.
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
