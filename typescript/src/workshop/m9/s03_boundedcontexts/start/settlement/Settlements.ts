import type { Money } from '../../../../shared/Money.js';
import { ScreeningTable } from '../../ScreeningTable.js';
import { Screening } from '../model/Screening.js';

export class Settlements {
  settle(screeningId: string, revenue: Money): string {
    const screening = new Screening(ScreeningTable.find(screeningId));
    const title = screening.originalTitle ?? screening.title;
    return `${screening.distributor}: ${title} ${revenue.percent(screening.distributorPercent()).toString()}`;
  }
}
