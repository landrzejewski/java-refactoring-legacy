import { requireNonNull } from '../../../../../shared/requireNonNull.js';
import type { LocalDate } from '../../../../shared/time.js';
import type { Screening } from '../repertoire/Screening.js';
import type { Screenings } from '../repertoire/Screenings.js';
import type { BookingService } from '../sales/BookingService.js';
import type { SoldTickets } from '../sales/SoldTickets.js';
import { Formats } from '../shared/Formats.js';

/** Raport dzienny i rozliczenie z dystrybutorem. Czyta tylko dane opublikowane przez sprzedaż i repertuar. */
export class ReportService {
  private readonly bookings: BookingService;
  private readonly screenings: Screenings;

  constructor(bookings: BookingService, screenings: Screenings) {
    this.bookings = requireNonNull(bookings, 'bookings');
    this.screenings = requireNonNull(screenings, 'screenings');
  }

  dailyReport(day: LocalDate): string {
    let sb = '';
    sb += 'RAPORT DZIENNY ' + day.toString() + '\n';
    const byTitle = new Map<string, number[]>();
    let fees = 0;
    let tickets = 0;
    for (const sold of this.bookings.soldTickets()) {
      const screening: Screening = this.screenings.find(sold.screeningId)!;
      if (!screening.start.toLocalDate().equals(day)) {
        continue;
      }
      let row = byTitle.get(screening.title);
      if (row === undefined) {
        row = [0, 0];
        byTitle.set(screening.title, row);
      }
      row[0] = row[0]! + sold.tickets;
      row[1] = row[1]! + sold.ticketsSum;
      fees = fees + (sold.total - sold.ticketsSum);
      tickets = tickets + sold.tickets;
    }
    let revenue = 0;
    // TreeMap w oryginale - tytuły posortowane
    for (const title of [...byTitle.keys()].sort()) {
      const row = byTitle.get(title)!;
      sb += title + ': ' + Math.trunc(row[0]!) + ' bil., ' + Formats.amount(row[1]!) + '\n';
      revenue = revenue + row[1]!;
    }
    sb += 'Biletow: ' + tickets + '\n';
    sb += 'Przychod z biletow: ' + Formats.amount(revenue) + '\n';
    sb += 'Oplaty rezerwacyjne: ' + Formats.amount(fees) + '\n';
    sb += 'Netto (bez VAT 8%): ' + Formats.amount(revenue / 1.08) + '\n';
    return sb;
  }

  settlement(title: string, week: number): string {
    let revenue = 0;
    const paid: readonly SoldTickets[] = this.bookings.soldTickets();
    for (const sold of paid) {
      if (this.screenings.find(sold.screeningId)!.title === title) {
        revenue = revenue + sold.ticketsSum;
      }
    }
    let share: number;
    if (week === 1) {
      share = revenue * 0.50;
    } else if (week === 2) {
      share = revenue * 0.40;
    } else {
      share = revenue * 0.35;
    }
    if (share < 500.00) {
      share = 500.00;
    }
    return 'ROZLICZENIE ' + title + ' tydzien ' + week + ': przychod '
      + Formats.amount(revenue) + ', dla dystrybutora ' + Formats.amount(share);
  }
}
