package pl.training.exercises.m9.ex04_returns_layers.solution.returns.application;

import java.math.BigDecimal;

import pl.training.exercises.m9.ex04_returns_layers.solution.returns.domain.Reason;
import pl.training.exercises.m9.ex04_returns_layers.solution.returns.domain.ReturnRepository;
import pl.training.exercises.m9.ex04_returns_layers.solution.returns.domain.ReturnRequest;

/**
 * Przypadek użycia „zgłoś zwrot”: kolejność kroków (reguły dziedziny, zapis, wynik), bez obliczeń.
 * Ten sam przypadek użycia obsłuży kanał telefoniczny biura obsługi klienta.
 */
public class RequestReturnUseCase {
    private final ReturnRepository returns;

    public RequestReturnUseCase(ReturnRepository returns) {
        this.returns = returns;
    }

    public AcceptedReturn request(String orderId, BigDecimal paid, int daysSinceDelivery, Reason reason) {
        ReturnRequest request = ReturnRequest.request(returns.nextId(), orderId, paid, daysSinceDelivery, reason);
        returns.save(request);
        return new AcceptedReturn(request.id(), request.refund());
    }
}
