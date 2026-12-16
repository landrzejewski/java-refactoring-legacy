import { ScreeningTable } from '../../ScreeningTable.js';
import { Screening } from '../model/Screening.js';

export class Sales {
  ticketPrice(screeningId: string, row: number): string {
    const screening = new Screening(ScreeningTable.find(screeningId));
    return screening.price(row).toString();
  }
}
