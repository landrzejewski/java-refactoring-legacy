import { LocalDate, LocalDateTime, systemClock } from '../../../shared/time.js';
import { Loyalty } from './loyalty/index.js';
import { NotificationService } from './notifications/index.js';
import { Screenings } from './repertoire/index.js';
import { ReportService } from './reporting/index.js';
import { BookingService, type SalesEvent } from './sales/index.js';

/**
 * Krok 4 (rozwiązanie): modularny monolit. Moduły wystawiają wąskie API w index.ts, a ich wnętrza leżą
 * w podkatalogach internal. Dozwolone zależności zapisuje test S06ArchitectureTest, więc każda nowa wymaga
 * świadomej decyzji.
 *
 * Kompilator TypeScriptu nie zna widoczności pakietowej. W produkcji granicy pilnuje reguła lintera
 * (np. import/no-restricted-paths w eslint), dependency-cruiser albo osobne paczki z polem "exports".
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
