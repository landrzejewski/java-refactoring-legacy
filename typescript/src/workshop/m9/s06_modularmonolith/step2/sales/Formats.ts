/** Format kwot ("114.00"). */
export class Formats {
  private constructor() {}

  static amount(value: number): string {
    return value.toFixed(2);
  }
}
