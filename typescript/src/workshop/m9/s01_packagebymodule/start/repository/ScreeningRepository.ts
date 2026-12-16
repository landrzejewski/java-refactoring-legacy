import { Money } from '../../../../shared/Money.js';
import { Screening } from '../model/Screening.js';

export class ScreeningRepository {
  private readonly rows = new Map<string, Screening>();

  constructor() {
    this.save(new Screening('S1', 'Diuna', Money.of('40.00'), 12));
    this.save(new Screening('S2', 'Amator', Money.of('25.00'), 3));
  }

  find(id: string): Screening | undefined {
    return this.rows.get(id);
  }

  all(): Screening[] {
    return [...this.rows.values()];
  }

  save(screening: Screening): void {
    this.rows.set(screening.id, screening);
  }
}
