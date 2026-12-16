/** Seans w języku repertuaru: pozycja programu, którą widać na plakacie. */
export class ProgrammeEntry {
  constructor(
    readonly title: string,
    readonly hall: string,
    readonly format: string,
    readonly guestVisit: boolean,
  ) {}

  poster(): string {
    return `${this.title}, ${this.hall}, ${this.format}${this.guestVisit ? ', spotkanie z gościem' : ''}`;
  }
}
