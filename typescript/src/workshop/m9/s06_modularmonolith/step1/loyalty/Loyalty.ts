import { LegacyDb } from '../LegacyDb.js';

/** Program lojalnościowy. Na razie tylko odczyt: punkty nalicza i odbiera sprzedaż. */
export class Loyalty {
  points(email: string): number {
    return LegacyDb.LOYALTY.get(email) ?? 0;
  }
}
