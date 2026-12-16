import { existsSync } from 'node:fs';
import { join } from 'node:path';
import { pathToFileURL } from 'node:url';

import { CinemaManager } from '../../../../../src/workshop/m9/s06_modularmonolith/start/CinemaManager.js';
import type { LocalDate, LocalDateTime } from '../../../../../src/workshop/shared/time.js';
import { workshopDir } from '../../../support/paths.js';
import type { CinemaUnderTest } from '../CinemaUnderTest.js';

interface Effects {
  readonly LegacyDb?: { clear(): void };
  readonly LegacyMailer?: { readonly SENT: string[] };
  readonly LegacyPaymentGateway?: { readonly CHARGES: string[] };
}

/**
 * Po "warsztat.sh jump" w katalogu start leży późniejszy krok: LegacyDb już nie ma, a skrzynka i bramka
 * są w katalogach modułów. Dlatego szukamy pierwszego istniejącego pliku zamiast importować go na stałe.
 */
async function load(...candidates: string[]): Promise<Effects> {
  const file = candidates
    .map((path) => join(workshopDir('m9', 's06_modularmonolith', 'start'), path))
    .find((path) => existsSync(path));
  return file === undefined ? {} : await import(pathToFileURL(file).href) as Effects;
}

const { LegacyDb } = await load('LegacyDb.ts');
const { LegacyMailer } = await load('LegacyMailer.ts', 'notifications/LegacyMailer.ts');
const { LegacyPaymentGateway } = await load('LegacyPaymentGateway.ts', 'payments/LegacyPaymentGateway.ts');

/** Adapter wariantu start dla S06Script (dostęp do haka CinemaManager.clock). */
export class Driver implements CinemaUnderTest {
  private cinema = new CinemaManager();

  reset(): void {
    LegacyDb?.clear();
    LegacyMailer!.SENT.length = 0;
    LegacyPaymentGateway!.CHARGES.length = 0;
    this.cinema = new CinemaManager();
  }

  clock(clock: () => LocalDateTime): void {
    CinemaManager.clock = clock;
  }

  addScreening(id: string, title: string, format: number, start: LocalDateTime, rows: number,
    seatsPerRow: number, vipFromRow: number): void {
    this.cinema.addScreening(id, title, format, start, rows, seatsPerRow, vipFromRow);
  }

  book(screeningId: string, email: string, phone: string | null, seats: string[], types: string[],
    web: boolean, ownGlasses: boolean): string {
    return this.cinema.book(screeningId, email, phone, seats, types, web, ownGlasses);
  }

  pay(bookingId: string, card: string | null): string {
    return this.cinema.pay(bookingId, card);
  }

  cancel(bookingId: string): string {
    return this.cinema.cancel(bookingId);
  }

  expireOld(): void {
    this.cinema.expireOld();
  }

  use(bookingId: string): string {
    return this.cinema.use(bookingId);
  }

  loyaltyPoints(email: string): number {
    return this.cinema.loyaltyPoints(email);
  }

  freeSeats(screeningId: string): string[] {
    return this.cinema.freeSeats(screeningId);
  }

  dailyReport(day: LocalDate): string {
    return this.cinema.dailyReport(day);
  }

  settlement(title: string, week: number): string {
    return this.cinema.settlement(title, week);
  }

  sentMessages(): readonly string[] {
    return Object.freeze([...LegacyMailer!.SENT]);
  }

  gatewayOperations(): readonly string[] {
    return Object.freeze([...LegacyPaymentGateway!.CHARGES]);
  }
}
