/** Właściciel punktów i reguły "punkt za każde pełne 10 zł za bilety". */
export class Loyalty {
  private readonly pointsByEmail = new Map<string, number>();

  points(email: string): number {
    return this.pointsByEmail.get(email) ?? 0;
  }

  pointsFor(ticketsSum: number): number {
    return Math.trunc(ticketsSum / 10);
  }

  award(email: string, ticketsSum: number): void {
    this.pointsByEmail.set(email, this.points(email) + this.pointsFor(ticketsSum));
  }

  takeBack(email: string, ticketsSum: number): void {
    this.pointsByEmail.set(email, Math.max(0, this.points(email) - this.pointsFor(ticketsSum)));
  }
}
