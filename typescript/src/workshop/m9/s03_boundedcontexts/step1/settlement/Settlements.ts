import type { Money } from '../../../../shared/Money.js';
import { ScreeningTable } from '../../ScreeningTable.js';
import { Screening } from '../model/Screening.js';
import { LicensedScreening } from './LicensedScreening.js';

export class Settlements {
  settle(screeningId: string, revenue: Money): string {
    const screening = licensed(new Screening(ScreeningTable.find(screeningId)));
    return `${screening.distributor}: ${screening.contractTitle} ${screening.distributorShare(revenue).toString()}`;
  }
}

/** Tłumaczenie wspólnego modelu na model rozliczeń. */
function licensed(screening: Screening): LicensedScreening {
  return new LicensedScreening(screening.distributor, screening.originalTitle ?? screening.title,
    screening.week, screening.isSpecial);
}
