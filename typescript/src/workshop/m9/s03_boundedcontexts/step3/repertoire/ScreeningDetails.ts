/**
 * Język opublikowany repertuaru: stabilny kontrakt dla innych modułów. Wieloznaczne "special"
 * ma tu nazwę, która mówi, co naprawdę się wydarzy.
 */
export interface ScreeningDetails {
  readonly title: string;
  readonly originalTitle: string | undefined;
  readonly format: string;
  readonly vipFromRow: number;
  readonly distributor: string;
  readonly week: number;
  readonly guestVisit: boolean;
}
