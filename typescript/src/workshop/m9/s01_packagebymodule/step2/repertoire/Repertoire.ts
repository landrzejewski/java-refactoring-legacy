import type { ScreeningOffer } from './ScreeningOffer.js';
import type { ScreeningRepository } from './ScreeningRepository.js';

/** Publiczne API modułu repertuaru. Tylko ten moduł zmienia liczbę wolnych miejsc. */
export class Repertoire {
  constructor(private readonly screenings: ScreeningRepository) {}

  listing(): string {
    return this.screenings.all()
      .map((s) => `${s.title} ${s.price.toString()} (${s.freeSeats})`)
      .join('; ');
  }

  /** Oferta seansu albo undefined, gdy takiego seansu nie ma. */
  offer(screeningId: string): ScreeningOffer | undefined {
    const screening = this.screenings.find(screeningId);
    return screening === undefined ? undefined
      : { title: screening.title, price: screening.price, freeSeats: screening.freeSeats };
  }

  takeSeats(screeningId: string, seats: number): void {
    const screening = this.screenings.find(screeningId)!;
    this.screenings.save(screening.withFreeSeats(screening.freeSeats - seats));
  }
}
