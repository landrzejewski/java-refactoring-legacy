import { ConcurrentChange } from './ConcurrentChange.js';
import { Screening } from './Screening.js';

interface Row {
  readonly customerBySeat: ReadonlyMap<string, string>;
  readonly version: number;
}

const EMPTY: Row = { customerBySeat: new Map(), version: 0 };

/**
 * Optymistyczna blokada: wiersz ma numer wersji, a save udaje się tylko wtedy, gdy wersja
 * nie zmieniła się od odczytu (w SQL: UPDATE ... WHERE id = ? AND version = ?).
 */
export class ScreeningRepository {
  private readonly rows = new Map<string, Row>();

  find(id: string): Screening {
    const row = this.rows.get(id) ?? EMPTY;
    return new Screening(id, row.customerBySeat, row.version);
  }

  save(screening: Screening): void {
    const current = (this.rows.get(screening.id) ?? EMPTY).version;
    if (current !== screening.version) {
      throw new ConcurrentChange(screening.id);
    }
    this.rows.set(screening.id, { customerBySeat: screening.customerBySeat(), version: current + 1 });
  }
}
