/** Opublikowany odczyt sprzedaży: opłacona albo wykorzystana rezerwacja, widziana oczami raportów. */
export interface SoldTickets {
  readonly screeningId: string;
  readonly tickets: number;
  readonly ticketsSum: number;
  readonly total: number;
}
