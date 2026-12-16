package pl.training.workshop.m9.s06_modularmonolith.start;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import pl.training.workshop.m9.s06_modularmonolith.CinemaUnderTest;

/**
 * Adapter wariantu start dla S06Script (ten sam pakiet, więc widzi hak CinemaManager.clock).
 * W trakcie pokazu w start leży kolejny krok, w którym skrzynka i bramka są już w innych pakietach,
 * a LegacyDb może nie istnieć. Dlatego szukamy ich po nazwie, a nie przez import.
 */
public final class Driver implements CinemaUnderTest {
    private CinemaManager cinema = new CinemaManager();

    @Override
    public void reset() {
        find("LegacyDb").ifPresent(Driver::clear);
        sentLog().clear();
        gatewayLog().clear();
        cinema = new CinemaManager();
    }

    @Override
    public void clock(Supplier<LocalDateTime> clock) {
        CinemaManager.clock = clock;
    }

    @Override
    public void addScreening(String id, String title, int format, LocalDateTime start, int rows, int seatsPerRow,
            int vipFromRow) {
        cinema.addScreening(id, title, format, start, rows, seatsPerRow, vipFromRow);
    }

    @Override
    public String book(String screeningId, String email, String phone, String[] seats, String[] types, boolean web,
            boolean ownGlasses) {
        return cinema.book(screeningId, email, phone, seats, types, web, ownGlasses);
    }

    @Override
    public String pay(String bookingId, String card) {
        return cinema.pay(bookingId, card);
    }

    @Override
    public String cancel(String bookingId) {
        return cinema.cancel(bookingId);
    }

    @Override
    public void expireOld() {
        cinema.expireOld();
    }

    @Override
    public String use(String bookingId) {
        return cinema.use(bookingId);
    }

    @Override
    public int loyaltyPoints(String email) {
        return cinema.loyaltyPoints(email);
    }

    @Override
    public List<String> freeSeats(String screeningId) {
        return cinema.freeSeats(screeningId);
    }

    @Override
    public String dailyReport(LocalDate day) {
        return cinema.dailyReport(day);
    }

    @Override
    public String settlement(String title, int week) {
        return cinema.settlement(title, week);
    }

    @Override
    public List<String> sentMessages() {
        return List.copyOf(sentLog());
    }

    @Override
    public List<String> gatewayOperations() {
        return List.copyOf(gatewayLog());
    }

    private static List<String> sentLog() {
        return log(find("LegacyMailer").or(() -> find("notifications.LegacyMailer")).orElseThrow(), "SENT");
    }

    private static List<String> gatewayLog() {
        return log(find("LegacyPaymentGateway").or(() -> find("payments.LegacyPaymentGateway")).orElseThrow(),
                "CHARGES");
    }

    private static Optional<Class<?>> find(String name) {
        try {
            return Optional.of(Class.forName(Driver.class.getPackageName() + "." + name));
        } catch (ClassNotFoundException missing) {
            return Optional.empty();
        }
    }

    @SuppressWarnings("unchecked")
    private static List<String> log(Class<?> type, String field) {
        try {
            return (List<String>) type.getField(field).get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void clear(Class<?> database) {
        try {
            database.getMethod("clear").invoke(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
