import type { LocalDateTime } from '../../../../shared/time.js';

/** Opublikowany opis seansu. Tylko do odczytu: miejsca zmienia wyłącznie moduł repertuaru. */
export interface ScreeningInfo {
  readonly title: string;
  readonly format: number;
  readonly start: LocalDateTime;
  readonly vipFromRow: number;
}
