package pl.training.workshop.m9.s06_modularmonolith.step3.sales;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import pl.training.workshop.m9.s06_modularmonolith.step3.payments.LegacyPaymentGateway;
import pl.training.workshop.m9.s06_modularmonolith.step3.repertoire.Screening;
import pl.training.workshop.m9.s06_modularmonolith.step3.repertoire.Screenings;
import pl.training.workshop.m9.s06_modularmonolith.step3.sales.SalesEvent.BookingCancelled;
import pl.training.workshop.m9.s06_modularmonolith.step3.sales.SalesEvent.BookingCreated;
import pl.training.workshop.m9.s06_modularmonolith.step3.sales.SalesEvent.BookingExpired;
import pl.training.workshop.m9.s06_modularmonolith.step3.sales.SalesEvent.PaymentDeclined;
import pl.training.workshop.m9.s06_modularmonolith.step3.sales.SalesEvent.TicketsPaid;
import pl.training.workshop.m9.s06_modularmonolith.step3.shared.Formats;

/**
 * Krok 3: sprzedaż ogłasza zdarzenia przez {@code Consumer<SalesEvent>} i nie wie, kto ich słucha.
 * Nie zna już ani powiadomień, ani programu lojalnościowego. Kolejność zdarzeń jest taka sama jak kolejność dawnych
 * wywołań, więc maile wychodzą w tej samej kolejności.
 */
public final class BookingService {
    private final PricingService pricing = new PricingService();
    private final BookingRepository bookings = new BookingRepository();
    private final Screenings screenings;
    private final Consumer<SalesEvent> events;
    private final Supplier<LocalDateTime> clock;

    public BookingService(Screenings screenings, Consumer<SalesEvent> events, Supplier<LocalDateTime> clock) {
        this.screenings = screenings;
        this.events = events;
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
        events.accept(new BookingCreated(id, email, screening.title(), seats, total));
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
            events.accept(new PaymentDeclined(bookingId, b.email()));
            return "ERROR: payment declined";
        }
        b.markPaid(card);
        events.accept(new TicketsPaid(bookingId, b.email(), b.phone(), b.total(), b.ticketsSum()));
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
        }
        // punkty odbiera się tylko za opłaconą rezerwację, dlatego 0 dla NEW
        events.accept(new BookingCancelled(bookingId, b.email(), refund, status == 1 ? b.ticketsSum() : 0));
        return "REFUND " + Formats.amount(refund);
    }

    public void expireOld() {
        LocalDateTime now = clock.get();
        for (Booking b : bookings.all()) {
            if (b.status() == 0
                    && Duration.between(b.createdAt(), now).toMinutes() >= 15) {
                b.status(3);
                screenings.find(b.screeningId()).release(b.seats());
                events.accept(new BookingExpired(b.id(), b.email()));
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
