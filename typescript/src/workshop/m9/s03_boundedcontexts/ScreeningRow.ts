/** Wiersz jednej, szerokiej tabeli screenings (stabilny): kolumny dokładane latami przez trzy działy. */
export interface ScreeningRow {
  readonly id: string;
  readonly title: string;
  readonly originalTitle: string | undefined;
  readonly hall: string;
  readonly format: string;
  readonly vipFromRow: number;
  readonly distributor: string;
  readonly week: number;
  readonly special: boolean;
}
