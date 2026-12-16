import type { ScreeningDetails } from '../repertoire/ScreeningDetails.js';
import { LicensedScreening } from './LicensedScreening.js';

/** Warstwa antykorupcyjna rozliczeń: tu zapada decyzja, że pokaz z gościem rozliczamy stałą stawką. */
export class LicenceTranslator {
  private constructor() {}

  static toLicensed(details: ScreeningDetails): LicensedScreening {
    return new LicensedScreening(details.distributor, details.originalTitle ?? details.title,
      details.week, details.guestVisit);
  }
}
