/**
 * Zdarzenie domenowe: fakt z przeszłości, opisany językiem sprzedaży. Zawiera wszystko, czego potrzebują
 * odbiorcy, więc nikt nie musi wracać do Sales z pytaniami.
 */
export interface TicketsPaid {
  readonly bookingId: string;
  readonly email: string;
  readonly amount: number;
}
