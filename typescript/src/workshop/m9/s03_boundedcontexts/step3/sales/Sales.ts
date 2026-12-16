import type { Repertoire } from '../repertoire/Repertoire.js';
import { ScreeningTranslator } from './ScreeningTranslator.js';

export class Sales {
  constructor(private readonly repertoire: Repertoire) {}

  ticketPrice(screeningId: string, row: number): string {
    return ScreeningTranslator.toPriced(this.repertoire.details(screeningId)).priceFor(row).toString();
  }
}
