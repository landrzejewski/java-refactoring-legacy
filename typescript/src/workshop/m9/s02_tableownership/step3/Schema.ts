import { IllegalStateError } from '../../../../shared/errors.js';
import type { Database, Table } from '../Database.js';

/**
 * Część wspólnej bazy przydzielona jednemu modułowi. W prawdziwej bazie to osobny schemat i użytkownik,
 * który ma uprawnienia tylko do swoich tabel.
 */
export class Schema {
  private readonly tables: ReadonlySet<string>;

  constructor(private readonly database: Database, private readonly module: string, ...tables: string[]) {
    this.tables = new Set(tables);
  }

  table(name: string): Table {
    if (!this.tables.has(name)) {
      throw new IllegalStateError(`module ${this.module} does not own table ${name}`);
    }
    return this.database.table(`${this.module}.${name}`);
  }
}
