package pl.training.workshop.m7.s03_break_responsibilities.step2;

import java.math.BigDecimal;


/**
 * Obiekt wyniku cennika: wszystkie wartości potrzebne dalszym krokom. Dzięki niemu koordynator i wiadomość
 * nie liczą sumy ani rabatu drugi raz - każda wartość ma jedno miejsce obliczenia.
 */
record Price(BigDecimal net, BigDecimal discount, BigDecimal total) {
}
