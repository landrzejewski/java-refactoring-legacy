package pl.training.exercises.m6.ex10_carrier_adapter.solution;

/** Cel: zamówienie kuriera w języku sklepu - waga w gramach, kod pocztowy jak w adresie klienta. */
interface CarrierGateway {
    Booking book(String reference, int weightGrams, String postCode);
}
