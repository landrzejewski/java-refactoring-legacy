package pl.training.exercises.m9.ex04_returns_layers.solution.returns.domain;

/** Zgłoszenie narusza regułę zwrotów. Treść to powód odrzucenia. */
public class ReturnRejected extends RuntimeException {
    public ReturnRejected(String reason) {
        super(reason);
    }
}
