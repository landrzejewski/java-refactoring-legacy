/** Stabilny kontrakt sceny: plakat (repertuar), cena biletu (sprzedaż), rozliczenie z dystrybutorem (rozliczenia). */
export interface CinemaApi {
  poster(screeningId: string): string;

  ticketPrice(screeningId: string, row: number): string;

  settle(screeningId: string, revenue: string): string;
}
