import { LocalDate, LocalDateTime, systemClock } from '../../../shared/time.js';
import { Loyalty } from './loyalty/Loyalty.js';
import { NotificationService } from './notifications/NotificationService.js';
import { Screenings } from './repertoire/Screenings.js';
import { ReportService } from './reporting/ReportService.js';
import { BookingService } from './sales/BookingService.js';
import type { SalesEvent } from './sales/SalesEvent.js';

/**
 * Krok 3: sprzedaż ogłasza zdarzenia, a program lojalnościowy i powiadomienia ich słuchają. Format kwot trafia
 * do małego wspólnego jądra. Cykl sprzedaż - powiadomienia znika. Kolejność odbiorców jest jawna w publish.
 */
export class CinemaManager {
  /** Hak dla testów dodany "na chwilę" w 2019 roku. */
  static clock: () => LocalDateTime = () => systemClock.now();

  private readonly screenings = new Screenings();
  private readonly loyalty = new Loyalty();
  private readonly notifications = new NotificationService(this.loyalty);
  private readonly bookings = new BookingService(this.screenings, (event) => this.publish(event),
    () => CinemaManager.clock());
  private readonly reports = new ReportService(this.bookings, this.screenings);

  addScreening(id: string, title: string, format: number,
    start: LocalDateTime, rows: number, seatsPerRow: number, vipFromRow: number): void {
    this.screenings.add(id, title, format, start, rows, seatsPerRow, vipFromRow);
  }

  book(screeningId: string, email: string, phone: string | null,
    seats: string[] | null, types: string[] | null, web: boolean, ownGlasses: boolean): string {
    return this.bookings.book(screeningId, email, phone, seats, types, web, ownGlasses);
  }

  pay(bookingId: string, card: string | null): string {
    return this.bookings.pay(bookingId, card);
  }

  cancel(bookingId: string): string {
    return this.bookings.cancel(bookingId);
  }

  expireOld(): void {
    this.bookings.expireOld();
  }

  use(bookingId: string): string {
    return this.bookings.use(bookingId);
  }

  loyaltyPoints(email: string): number {
    return this.loyalty.points(email);
  }

  dailyReport(day: LocalDate): string {
    return this.reports.dailyReport(day);
  }

  settlement(title: string, week: number): string {
    return this.reports.settlement(title, week);
  }

  freeSeats(screeningId: string): string[] {
    return this.screenings.freeSeats(screeningId);
  }

  private publish(event: SalesEvent): void {
    this.loyalty.on(event);
    this.notifications.on(event);
  }
}
