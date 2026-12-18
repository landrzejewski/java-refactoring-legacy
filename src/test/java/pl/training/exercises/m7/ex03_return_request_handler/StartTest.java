package pl.training.exercises.m7.ex03_return_request_handler;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/ex03 start")
final class StartTest extends ReturnHandlingContractTest {
    @Override
    protected ReturnHandling newHandler(RefundGateway gateway, Mailer mailer) {
        return new pl.training.exercises.m7.ex03_return_request_handler.start.ReturnRequestHandler(gateway, mailer);
    }
}
