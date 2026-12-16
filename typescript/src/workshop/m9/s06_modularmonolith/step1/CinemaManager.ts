import { LocalDate, LocalDateTime, systemClock } from '../../../shared/time.js';
import { Loyalty } from './loyalty/Loyalty.js';
import { NotificationService } from './notifications/NotificationService.js';
import { Screenings } from './repertoire/Screenings.js';
import { ReportService } from './reporting/ReportService.js';
import { BookingRepository } from './sales/BookingRepository.js';
import { BookingService } from './sales/BookingService.js';

/**
 * Krok 1: klasy trafiają do modułów nazwanych od obszarów biznesu, a CinemaManager zostaje samą fasadą.
 * Ciała metod przeniesiono bez zmian. Moduły nadal spotykają się w globalnej bazie LegacyDb.
 */
export class CinemaManager {
  /** Hak dla testów dodany "na chwilę" w 2019 roku. */
  static clock: () => LocalDateTime = () => systemClock.now();

  private readonly screenings = new Screenings();
  private readonly loyalty = new Loyalty();
  private readonly repository = new BookingRepository();
  private readonly bookings = new BookingService(this.repository, new NotificationService(),
    () => CinemaManager.clock());
  private readonly reports = new ReportService(this.repository);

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
}
