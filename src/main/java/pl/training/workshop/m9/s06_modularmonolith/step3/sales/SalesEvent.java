package pl.training.workshop.m9.s06_modularmonolith.step3.sales;

/**
 * Krok 3: zdarzenia sprzedaży dla innych modułów, zebrane w jednym zapieczętowanym typie. Opisują fakty
 * (czas przeszły) i zawierają wszystkie dane potrzebne odbiorcom, więc nikt nie musi dopytywać sprzedaży.
 * Są częścią API modułu: zmienia się je z zachowaniem zgodności.
 */
public sealed interface SalesEvent {
    String bookingId();

    String email();

    record BookingCreated(String bookingId, String email, String title, String[] seats, double total)
            implements SalesEvent {
    }

    record PaymentDeclined(String bookingId, String email) implements SalesEvent {
    }

    record TicketsPaid(String bookingId, String email, String phone, double total, double ticketsSum)
            implements SalesEvent {
    }

    record BookingExpired(String bookingId, String email) implements SalesEvent {
    }

    /** @param ticketsSum wartość opłaconych biletów; 0, gdy rezerwacji nie opłacono */
    record BookingCancelled(String bookingId, String email, double refund, double ticketsSum)
            implements SalesEvent {
    }
}
