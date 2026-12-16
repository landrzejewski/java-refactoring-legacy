/** Format kwot ("114.00"). Wspólne jądro: mały kod bez reguł biznesowych, którego może używać każdy moduł. */
export class Formats {
  private constructor() {}

  static amount(value: number): string {
    return value.toFixed(2);
  }
}
