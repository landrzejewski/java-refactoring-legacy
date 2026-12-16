export class LoyaltyRepository {
  private readonly points = new Map<string, number>();

  find(email: string): number {
    return this.points.get(email) ?? 0;
  }

  save(email: string, value: number): void {
    this.points.set(email, value);
  }
}
