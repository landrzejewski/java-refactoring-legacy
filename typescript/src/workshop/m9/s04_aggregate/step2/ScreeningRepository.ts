import { Screening } from './Screening.js';

/** Jak baza danych: find oddaje kopię, a save zapisuje cały agregat. Wygrywa ostatni zapis. */
export class ScreeningRepository {
  private readonly rows = new Map<string, ReadonlyMap<string, string>>();

  find(id: string): Screening {
    return new Screening(id, this.rows.get(id) ?? new Map());
  }

  save(screening: Screening): void {
    this.rows.set(screening.id, screening.customerBySeat());
  }
}
