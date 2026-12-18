package pl.training.workshop.m9.s04_aggregate.step3;

/**
 * Ktoś inny zapisał ten sam agregat po naszym odczycie. Trzeba wczytać go ponownie i spróbować jeszcze raz.
 * W JPA odpowiada mu {@code OptimisticLockException}.
 */
public final class ConcurrentChange extends RuntimeException {
    public ConcurrentChange(String aggregateId) {
        super("concurrent change of " + aggregateId);
    }
}
