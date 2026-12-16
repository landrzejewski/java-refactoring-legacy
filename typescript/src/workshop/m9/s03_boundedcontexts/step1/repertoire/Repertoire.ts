import { ScreeningTable } from '../../ScreeningTable.js';
import { Screening } from '../model/Screening.js';

export class Repertoire {
  poster(screeningId: string): string {
    const screening = new Screening(ScreeningTable.find(screeningId));
    return `${screening.title}, ${screening.hall}, ${screening.format}`
      + (screening.isSpecial ? ', spotkanie z gościem' : '');
  }
}
