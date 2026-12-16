import type { ScreeningRepository } from '../repository/ScreeningRepository.js';

export class RepertoireService {
  constructor(private readonly screenings: ScreeningRepository) {}

  listing(): string {
    return this.screenings.all()
      .map((s) => `${s.title} ${s.price.toString()} (${s.freeSeats})`)
      .join('; ');
  }
}
