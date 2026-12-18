package pl.training.exercises.m7.ex07_parcel_dispatcher;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/ex07 solution")
final class SolutionTest extends ParcelDispatcherContractTest {
    @Override
    protected Dispatcher dispatcher(CarrierDirectory carriers, Metrics metrics) {
        return new pl.training.exercises.m7.ex07_parcel_dispatcher.solution.ParcelDispatcher(carriers, metrics)::dispatch;
    }
}
