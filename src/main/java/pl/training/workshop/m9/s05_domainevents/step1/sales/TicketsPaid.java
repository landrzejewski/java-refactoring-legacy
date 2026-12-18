package pl.training.workshop.m9.s05_domainevents.step1.sales;

/**
 * Zdarzenie domenowe: fakt z przeszłości, opisany językiem sprzedaży. Zawiera wszystko, czego potrzebują
 * odbiorcy, więc nikt nie musi wracać do {@code Sales} z pytaniami. Należy do modułu nadawcy i jest częścią jego API.
 */
public record TicketsPaid(String bookingId, String email, int amount) {
}
