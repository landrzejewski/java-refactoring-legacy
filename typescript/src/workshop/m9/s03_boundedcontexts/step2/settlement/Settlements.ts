import type { Money } from '../../../../shared/Money.js';
import type { ScreeningRow } from '../../ScreeningRow.js';
import { ScreeningTable } from '../../ScreeningTable.js';
import { LicensedScreening } from './LicensedScreening.js';

export class Settlements {
  settle(screeningId: string, revenue: Money): string {
    const screening = licensed(ScreeningTable.find(screeningId));
    return `${screening.distributor}: ${screening.contractTitle} ${screening.distributorShare(revenue).toString()}`;
  }
}

/** Tłumaczenie wiersza na model rozliczeń. */
function licensed(row: ScreeningRow): LicensedScreening {
  return new LicensedScreening(row.distributor, row.originalTitle ?? row.title, row.week, row.special);
}
