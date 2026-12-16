/** Stabilny kontrakt sceny: to, co widzi klient aplikacji. Podział na katalogi nie może go zmienić. */
export interface CinemaApi {
  repertoire(): string;

  sell(screeningId: string, email: string, tickets: number): string;

  points(email: string): number;
}
