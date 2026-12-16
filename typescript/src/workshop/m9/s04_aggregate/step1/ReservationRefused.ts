/** Agregat odmówił operacji, bo złamałaby jego niezmiennik. */
export class ReservationRefused extends Error {
  override name = 'ReservationRefused';
}
