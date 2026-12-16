import type { Money } from '../../../../shared/Money.js';
import type { Repertoire } from '../repertoire/Repertoire.js';
import { LicenceTranslator } from './LicenceTranslator.js';

export class Settlements {
  constructor(private readonly repertoire: Repertoire) {}

  settle(screeningId: string, revenue: Money): string {
    const screening = LicenceTranslator.toLicensed(this.repertoire.details(screeningId));
    return `${screening.distributor}: ${screening.contractTitle} ${screening.distributorShare(revenue).toString()}`;
  }
}
