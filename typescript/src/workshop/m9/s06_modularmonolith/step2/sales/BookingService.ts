import { Duration, type LocalDateTime } from '../../../../shared/time.js';
import type { Loyalty } from '../loyalty/Loyalty.js';
import type { NotificationService } from '../notifications/NotificationService.js';
import { LegacyPaymentGateway } from '../payments/LegacyPaymentGateway.js';
import type { Screening } from '../repertoire/Screening.js';
import type { Screenings } from '../repertoire/Screenings.js';
import { Booking } from './Booking.js';
import { BookingRepository } from './BookingRepository.js';
import { Formats } from './Formats.js';
import { PricingService } from './PricingService.js';
import type { SoldTickets } from './SoldTickets.js';

/** Sprzedaż: rezerwacje i ich cykl życia. O miejsca prosi repertuar, o punkty program lojalnościowy. */
export class BookingService {
  private readonly pricing = new PricingService();
  private readonly bookings = new BookingRepository();

  constructor(
    private readonly screenings: Screenings,
    private readonly loyalty: Loyalty,
    private readonly notifications: NotificationService,
    private readonly clock: () => LocalDateTime,
  ) {}

  book(screeningId: string, email: string, phone: string | null,
    seats: string[] | null, types: string[] | null, web: boolean, ownGlasses: boolean): string {
    const screening: Screening | undefined = this.screenings.find(screeningId);
    if (screening === undefined) {
      return 'ERROR: no screening ' + screeningId;
    }
    if (seats === null || seats.length === 0) {
      return 'ERROR: no seats';
    }
    if (types === null || types.length !== seats.length) {
      return 'ERROR: types do not match seats';
    }
    const refusal = screening.refusal(seats);
    if (refusal !== undefined) {
      return 'ERROR: ' + refusal;
    }
    const sum = this.pricing.ticketsSum(screening.format, screening.start, screening.vipFromRow,
      seats, types, ownGlasses);
    const total = sum + this.pricing.bookingFee(web, seats.length);
    const id = this.bookings.nextId();
    screening.take(seats);
    this.bookings.save(new Booking(id, screeningId, email, phone, seats, types, web,
      total, this.clock(), sum));
    this.notifications.bookingCreated(email, id, screening.title, seats, total);
    return id;
  }

  pay(bookingId: string, card: string | null): string {
    const b = this.bookings.find(bookingId);
    if (b === undefined) {
      return 'ERROR: no booking';
    }
    const status = b.status;
    if (status === 1) {
      return 'ERROR: already paid';
    } else if (status === 2) {
      return 'ERROR: already used';
    } else if (status === 3) {
      return 'ERROR: expired';
    } else if (status === 4) {
      return 'ERROR: cancelled';
    }
    if (!LegacyPaymentGateway.charge(card, b.total)) {
      this.notifications.paymentDeclined(b.email, bookingId);
      return 'ERROR: payment declined';
    }
    b.markPaid(card);
    this.loyalty.award(b.email, b.ticketsSum);
    this.notifications.ticketsPaid(b.email, b.phone, bookingId, b.total, this.loyalty.pointsFor(b.ticketsSum));
    return 'OK';
  }

  cancel(bookingId: string): string {
    const b = this.bookings.find(bookingId);
    if (b === undefined) {
      return 'ERROR: no booking';
    }
    const status = b.status;
    if (status === 2 || status === 3 || status === 4) {
      return 'ERROR: cannot cancel';
    }
    const screening = this.screenings.find(b.screeningId)!;
    screening.release(b.seats);
    b.status = 4;
    let refund = 0;
    if (status === 1) {
      const now = this.clock();
      const start = screening.start;
      const tickets = b.ticketsSum;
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
        LegacyPaymentGateway.refund(b.card, refund);
      }
      this.loyalty.takeBack(b.email, tickets);
    }
    this.notifications.bookingCancelled(b.email, bookingId, refund);
    return 'REFUND ' + Formats.amount(refund);
  }

  expireOld(): void {
    const now = this.clock();
    for (const b of this.bookings.all()) {
      if (b.status === 0
        && Duration.between(b.createdAt, now).toMinutes() >= 15) {
        b.status = 3;
        this.screenings.find(b.screeningId)!.release(b.seats);
        this.notifications.bookingExpired(b.email, b.id);
      }
    }
  }

  use(bookingId: string): string {
    const b = this.bookings.find(bookingId);
    if (b === undefined) {
      return 'ERROR: no booking';
    }
    if (b.status !== 1) {
      return 'ERROR: not paid';
    }
    b.status = 2;
    return 'OK';
  }

  /** Odczyt dla raportów: tylko rezerwacje opłacone i wykorzystane, w kolejności powstania. */
  soldTickets(): readonly SoldTickets[] {
    return this.bookings.all()
      .filter((b) => b.status === 1 || b.status === 2)
      .map((b) => ({
        screeningId: b.screeningId, tickets: b.seats.length, ticketsSum: b.ticketsSum, total: b.total,
      }));
  }
}
