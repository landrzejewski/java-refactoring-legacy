package pl.training.exercises.m9.ex04_returns_layers.start;

import java.util.List;
import java.util.Map;

import pl.training.exercises.m9.ex04_returns_layers.HttpResponse;
import pl.training.exercises.m9.ex04_returns_layers.ReturnsApi;
import pl.training.exercises.m9.ex04_returns_layers.start.returns.ReturnController;
import pl.training.exercises.m9.ex04_returns_layers.start.returns.SqlReturnDao;

/** Składanie aplikacji. Testy rozmawiają z wariantem tylko przez tę klasę i kontrakt {@link ReturnsApi}. */
public final class ReturnsApp implements ReturnsApi {
    private final SqlReturnDao dao = new SqlReturnDao();
    private final ReturnController controller = new ReturnController(dao);

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ReturnsApp() {
    }

    @Override
    public HttpResponse post(Map<String, String> form) {
        return controller.handle(form);
    }

    @Override
    public List<String> storedReturns() {
        return dao.rows();
    }
}
