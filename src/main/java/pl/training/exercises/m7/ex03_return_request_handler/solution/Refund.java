package pl.training.exercises.m7.ex03_return_request_handler.solution;

import java.math.BigDecimal;

/** Obiekt wyniku działu finansów: kwota do oddania i potrącona opłata - liczone raz, czytane przez wiadomość. */
record Refund(BigDecimal amount, BigDecimal restockingFee) {
}
