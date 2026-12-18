package pl.training.workshop.m9.s06_modularmonolith.step2.sales;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Supplier;

import pl.training.workshop.m9.s06_modularmonolith.step2.loyalty.Loyalty;
import pl.training.workshop.m9.s06_modularmonolith.step2.notifications.NotificationService;
import pl.training.workshop.m9.s06_modularmonolith.step2.payments.LegacyPaymentGateway;
import pl.training.workshop.m9.s06_modularmonolith.step2.repertoire.Screening;
import pl.training.workshop.m9.s06_modularmonolith.step2.repertoire.Screenings;

/**
 * Krok 2: sprzedaż prosi repertuar o miejsca i program lojalnościowy o punkty. Nowa metoda
 * {@code soldTickets} publikuje odczyt dla raportów.
 *
 * <p>Uwaga: przy okazji {@code book} dostał klauzule strażnicze zamiast trzech zagnieżdżonych {@code if}
 * (Replace Nested Conditional with Guard Clauses). Kolejność sprawdzeń i komunikaty są te same.
 */
public final class BookingService {
    private final PricingService pricing = new PricingService();
    private final BookingRepository bookings = new BookingRepository();
    private final Screenings screenings;
    private final Loyalty loyalty;
    private final NotificationService notifications;
    private final Supplier<LocalDateTime> clock;

    public BookingService(Screenings screenings, Loyalty loyalty, NotificationService notifications,
            Supplier<LocalDateTime> clock) {
        this.screenings = screenings;
        this.loyalty = loyalty;
        this.notifications = notifications;
        this.clock = clock;
    }

    public String book(String screeningId, String email, String phone,
            String[] seats, String[] types, boolean web, boolean ownGlasses) {
        Screening screening = screenings.find(screeningId);
        if (screening == null) {
            return "ERROR: no screening " + screeningId;
        }
        if (seats == null || seats.length == 0) {
            return "ERROR: no seats";
        }
        if (types == null || types.length != seats.length) {
            return "ERROR: types do not match seats";
        }
        String refusal = screening.refusal(seats);
        if (refusal != null) {
            return "ERROR: " + refusal;
        }
        double sum = pricing.ticketsSum(screening.format(), screening.start(), screening.vipFromRow(),
                seats, types, ownGlasses);
        double total = sum + pricing.bookingFee(web, seats.length);
        String id = bookings.nextId();
        screening.take(seats);
        bookings.save(new Booking(id, screeningId, email, phone, seats, types, web,
                total, clock.get(), sum));
        notifications.bookingCreated(email, id, screening.title(), seats, total);
        return id;
    }

    public String pay(String bookingId, String card) {
        Booking b = bookings.find(bookingId);
        if (b == null) {
            return "ERROR: no booking";
        }
        int status = b.status();
        if (status == 1) {
            return "ERROR: already paid";
        } else if (status == 2) {
            return "ERROR: already used";
        } else if (status == 3) {
            return "ERROR: expired";
        } else if (status == 4) {
            return "ERROR: cancelled";
        }
        if (!LegacyPaymentGateway.charge(card, b.total())) {
            notifications.paymentDeclined(b.email(), bookingId);
            return "ERROR: payment declined";
        }
        b.markPaid(card);
        // było: reguła punktów i zapis do mapy LOYALTY w środku płatności
        loyalty.award(b.email(), b.ticketsSum());
        notifications.ticketsPaid(b.email(), b.phone(), bookingId, b.total(), loyalty.pointsFor(b.ticketsSum()));
        return "OK";
    }

    public String cancel(String bookingId) {
        Booking b = bookings.find(bookingId);
        if (b == null) {
            return "ERROR: no booking";
        }
        int status = b.status();
        if (status == 2 || status == 3 || status == 4) {
            return "ERROR: cannot cancel";
        }
        Screening screening = screenings.find(b.screeningId());
        screening.release(b.seats());
        b.status(4);
        double refund = 0;
        if (status == 1) {
            LocalDateTime now = clock.get();
            LocalDateTime start = screening.start();
            double tickets = b.ticketsSum();
            if (!now.isBefore(start)) {
                refund = 0;
            } else if (Duration.between(now, start).toHours() >= 24) {
                refund = tickets;
            } else {
                refund = tickets * 0.5;
            }
            refund = refund - 3.00;
            if (refund < 0) {
                refund = 0;
            }
            refund = Math.round(refund * 100) / 100.0;
            if (refund > 0) {
                LegacyPaymentGateway.refund(b.card(), refund);
            }
            loyalty.takeBack(b.email(), tickets);
        }
        notifications.bookingCancelled(b.email(), bookingId, refund);
        return "REFUND " + Formats.amount(refund);
    }

    public void expireOld() {
        LocalDateTime now = clock.get();
        for (Booking b : bookings.all()) {
            if (b.status() == 0
                    && Duration.between(b.createdAt(), now).toMinutes() >= 15) {
                b.status(3);
                screenings.find(b.screeningId()).release(b.seats());
                notifications.bookingExpired(b.email(), b.id());
            }
        }
    }

    public String use(String bookingId) {
        Booking b = bookings.find(bookingId);
        if (b == null) {
            return "ERROR: no booking";
        }
        if (b.status() != 1) {
            return "ERROR: not paid";
        }
        b.status(2);
        return "OK";
    }

    /** Odczyt dla raportów: tylko rezerwacje opłacone i wykorzystane, w kolejności powstania. */
    public List<SoldTickets> soldTickets() {
        return bookings.all().stream()
                .filter(b -> b.status() == 1 || b.status() == 2)
                .map(b -> new SoldTickets(b.screeningId(), b.seats().length, b.ticketsSum(), b.total()))
                .toList();
    }
}
