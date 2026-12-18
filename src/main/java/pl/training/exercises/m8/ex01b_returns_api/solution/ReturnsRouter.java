package pl.training.exercises.m8.ex01b_returns_api.solution;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import pl.training.exercises.m8.ex01b_returns_api.ReturnRoute;
import pl.training.exercises.m8.ex01b_returns_api.ReturnsApi;
import pl.training.exercises.m8.ex01b_returns_api.ReturnsRequest;
import pl.training.exercises.m8.ex01b_returns_api.RoutedReturnsApi;

/** Punkt przechwycenia: kieruje ruchem wyłącznie po nazwie operacji. Operacja spoza tabeli trafia do legacy. */
final class ReturnsRouter implements RoutedReturnsApi {
    private static final String FALLBACK = "legacy";

    private final Map<String, ReturnsApi> handlers;
    private final Map<String, ReturnRoute> routes = new LinkedHashMap<>();

    ReturnsRouter(Map<String, ReturnsApi> handlers, List<ReturnRoute> routes) {
        this.handlers = Map.copyOf(handlers);
        routes.forEach(route -> this.routes.put(route.operation(), route));
    }

    @Override
    public String handle(ReturnsRequest request) {
        String handler = Optional.ofNullable(routes.get(request.operation())).map(ReturnRoute::handler).orElse(FALLBACK);
        return handlers.get(handler).handle(request);
    }

    @Override
    public List<ReturnRoute> routes() {
        return List.copyOf(routes.values());
    }

    @Override
    public void routeTo(String operation, String handler) {
        if (!handlers.containsKey(handler)) {
            throw new IllegalArgumentException("unknown handler " + handler);
        }
        routes.computeIfPresent(operation, (name, route) -> route.to(handler));
    }
}
