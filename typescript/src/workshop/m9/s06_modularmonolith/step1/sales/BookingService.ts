import { Duration, LocalDateTime } from '../../../../shared/time.js';
import { LegacyDb } from '../LegacyDb.js';
import type { NotificationService } from '../notifications/NotificationService.js';
import { LegacyPaymentGateway } from '../payments/LegacyPaymentGateway.js';
import { Booking } from './Booking.js';
import type { BookingRepository } from './BookingRepository.js';
import { Formats } from './Formats.js';
import { PricingService } from './PricingService.js';

/** Sprzedaż: rezerwacje i ich cykl życia. Nadal zmienia miejsca repertuaru i punkty programu lojalnościowego. */
export class BookingService {
  private readonly pricing = new PricingService();

  constructor(
    private readonly bookings: BookingRepository,
    private readonly notifications: NotificationService,
    private readonly clock: () => LocalDateTime,
  ) {}

  book(screeningId: string, email: string, phone: string | null,
    seats: string[] | null, types: string[] | null, web: boolean, ownGlasses: boolean): string {
    const s = LegacyDb.SCREENINGS.get(screeningId);
    if (s != null) {
      if (seats != null && seats.length > 0) {
        if (types != null && types.length === seats.length) {
          const taken = s[6] as Set<string>;
          for (const seat of seats) {
            if (taken.has(seat)) {
              return 'ERROR: seat taken ' + seat;
            }
            const row = parseInt(seat.substring(1), 10);
            const letter = seat.charCodeAt(0);
            if (row > (s[3] as number) || letter - 'A'.charCodeAt(0) >= (s[4] as number)) {
              return 'ERROR: no such seat ' + seat;
            }
          }
          const sum = this.pricing.ticketsSum(s[1] as number, s[2] as LocalDateTime, s[5] as number,
            seats, types, ownGlasses);
          const total = sum + this.pricing.bookingFee(web, seats.length);
          const id = this.bookings.nextId();
          for (const seat of seats) {
            taken.add(seat);
          }
          this.bookings.save(new Booking(id, screeningId, email, phone, seats, types, web,
            total, this.clock(), sum));
          this.notifications.bookingCreated(email, id, s[0] as string, seats, total);
          return id;
        } else {
          return 'ERROR: types do not match seats';
        }
      } else {
        return 'ERROR: no seats';
      }
    } else {
      return 'ERROR: no screening ' + screeningId;
    }
  }

  pay(bookingId: string, card: string | null): string {
    const b = this.bookings.find(bookingId);
    if (b == null) {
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
    const email = b.email;
    const points = Math.trunc(b.ticketsSum / 10);
    LegacyDb.LOYALTY.set(email, (LegacyDb.LOYALTY.get(email) ?? 0) + points);
    this.notifications.ticketsPaid(email, b.phone, bookingId, b.total, points);
    return 'OK';
  }

  cancel(bookingId: string): string {
    const b = this.bookings.find(bookingId);
    if (b == null) {
      return 'ERROR: no booking';
    }
    const status = b.status;
    if (status === 2 || status === 3 || status === 4) {
      return 'ERROR: cannot cancel';
    }
    const s = LegacyDb.SCREENINGS.get(b.screeningId)!;
    const taken = s[6] as Set<string>;
    for (const seat of b.seats) {
      taken.delete(seat);
    }
    b.status = 4;
    let refund = 0;
    if (status === 1) {
      const now = this.clock();
      const start = s[2] as LocalDateTime;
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
      const email = b.email;
      const points = Math.trunc(tickets / 10);
      LegacyDb.LOYALTY.set(email, Math.max(0, (LegacyDb.LOYALTY.get(email) ?? 0) - points));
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
        const s = LegacyDb.SCREENINGS.get(b.screeningId)!;
        const taken = s[6] as Set<string>;
        for (const seat of b.seats) {
          taken.delete(seat);
        }
        this.notifications.bookingExpired(b.email, b.id);
      }
    }
  }

  use(bookingId: string): string {
    const b = this.bookings.find(bookingId);
    if (b == null) {
      return 'ERROR: no booking';
    }
    if (b.status !== 1) {
      return 'ERROR: not paid';
    }
    b.status = 2;
    return 'OK';
  }
}
