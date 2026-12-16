package pl.training.workshop.m9.s05_domainevents.step2.sales;

/**
 * Zdarzenie domenowe: fakt z przeszłości, opisany językiem sprzedaży. Zawiera wszystko, czego potrzebują
 * odbiorcy, więc nikt nie musi wracać do Sales z pytaniami.
 */
public record TicketsPaid(String bookingId, String email, int amount) {
}
