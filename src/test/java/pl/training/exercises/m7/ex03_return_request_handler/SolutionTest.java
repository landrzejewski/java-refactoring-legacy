package pl.training.exercises.m7.ex03_return_request_handler;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/ex03 solution")
final class SolutionTest extends ReturnHandlingContractTest {
    @Override
    protected ReturnHandling newHandler(RefundGateway gateway, Mailer mailer) {
        return new pl.training.exercises.m7.ex03_return_request_handler.solution.ReturnRequestHandler(gateway, mailer);
    }
}
