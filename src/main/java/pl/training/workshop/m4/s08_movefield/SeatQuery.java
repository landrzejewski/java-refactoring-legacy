package pl.training.workshop.m4.s08_movefield;

/**
 * Stabilne wejście testu: każdy wariant buduje z niego własne Hall i Screening.
 * Próg VIP trafia do seansu (start, step1) albo do sali (step2, step3), co pokazuje w teście,
 * że Move Field zmienił konstruktory.
 *
 * @param hall       nazwa sali
 * @param vipFromRow od którego rzędu miejsca są VIP
 * @param format     legacy kod formatu: 1 = 2D, 2 = 3D, 3 = IMAX
 * @param row        rząd, dla którego liczymy cenę
 */
public record SeatQuery(String hall, int vipFromRow, int format, int row) {
}
