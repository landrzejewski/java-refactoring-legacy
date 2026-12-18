package pl.training.exercises.m9.ex04_returns_layers.solution;

import java.util.List;
import java.util.Map;

import pl.training.exercises.m9.ex04_returns_layers.HttpResponse;
import pl.training.exercises.m9.ex04_returns_layers.ReturnsApi;
import pl.training.exercises.m9.ex04_returns_layers.solution.returns.api.ReturnController;
import pl.training.exercises.m9.ex04_returns_layers.solution.returns.application.RequestReturnUseCase;
import pl.training.exercises.m9.ex04_returns_layers.solution.returns.infrastructure.InMemoryReturnRepository;

/** Składanie aplikacji: infrastruktura wstrzyknięta do przypadku użycia, przypadek użycia do kanału HTTP. */
public final class ReturnsApp implements ReturnsApi {
    private final InMemoryReturnRepository repository = new InMemoryReturnRepository();
    private final ReturnController controller = new ReturnController(new RequestReturnUseCase(repository));

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ReturnsApp() {
    }

    @Override
    public HttpResponse post(Map<String, String> form) {
        return controller.handle(form);
    }

    @Override
    public List<String> storedReturns() {
        return repository.rows();
    }
}
