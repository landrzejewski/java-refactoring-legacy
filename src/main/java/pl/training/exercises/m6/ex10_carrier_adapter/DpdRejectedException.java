package pl.training.exercises.m6.ex10_carrier_adapter;

/** Odrzucenie paczki przez DPD. Inne wyjątki API oznaczają awarię techniczną. */
public class DpdRejectedException extends RuntimeException {
    public DpdRejectedException(String message) {
        super(message);
    }
}
