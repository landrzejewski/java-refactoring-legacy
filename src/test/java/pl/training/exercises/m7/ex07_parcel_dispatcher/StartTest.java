package pl.training.exercises.m7.ex07_parcel_dispatcher;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/ex07 start")
final class StartTest extends ParcelDispatcherContractTest {
    @Override
    protected Dispatcher dispatcher(CarrierDirectory carriers, Metrics metrics) {
        return new pl.training.exercises.m7.ex07_parcel_dispatcher.start.ParcelDispatcher(carriers, metrics)::dispatch;
    }
}
