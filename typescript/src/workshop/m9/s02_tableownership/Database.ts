/** Wiersz tabeli: nazwa kolumny i wartość. */
export class Row {
  private readonly columns = new Map<string, string | number>();

  set(column: string, value: string | number): this {
    this.columns.set(column, value);
    return this;
  }

  text(column: string): string {
    return this.columns.get(column) as string;
  }

  number(column: string): number {
    return (this.columns.get(column) ?? 0) as number;
  }
}

/** Tabela z kluczem głównym; wiersze w kolejności wstawiania. */
export class Table {
  private readonly rows = new Map<string, Row>();

  get size(): number {
    return this.rows.size;
  }

  find(key: string): Row | undefined {
    return this.rows.get(key);
  }

  findOrCreate(key: string): Row {
    let row = this.rows.get(key);
    if (row === undefined) {
      row = new Row();
      this.rows.set(key, row);
    }
    return row;
  }

  all(): Row[] {
    return [...this.rows.values()];
  }
}

/**
 * Jedna wspólna baza aplikacji (stabilna część sceny). Każdy, kto ma do niej dostęp, może czytać
 * i zmieniać każdą tabelę - dokładnie tak działa wspólny schemat w prawdziwym monolicie.
 */
export class Database {
  private readonly tables = new Map<string, Table>();

  table(name: string): Table {
    let table = this.tables.get(name);
    if (table === undefined) {
      table = new Table();
      this.tables.set(name, table);
    }
    return table;
  }
}
