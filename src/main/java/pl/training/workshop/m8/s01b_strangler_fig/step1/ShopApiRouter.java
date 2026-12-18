package pl.training.workshop.m8.s01b_strangler_fig.step1;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import pl.training.workshop.m8.s01b_strangler_fig.Request;
import pl.training.workshop.m8.s01b_strangler_fig.Route;
import pl.training.workshop.m8.s01b_strangler_fig.RoutedApi;
import pl.training.workshop.m8.s01b_strangler_fig.ShopApi;

/**
 * Punkt przechwycenia figowca dusiciela. Wyłącznie kieruje ruchem według nazwy operacji: nie czyta
 * parametrów, nie zna danych ani reguł biznesowych. Gdyby zaczął je zawierać, powstałby trzeci system.
 * Operacja spoza tabeli trafia do starego systemu.
 */
final class ShopApiRouter implements RoutedApi {
    private static final String FALLBACK = "legacy";

    private final Map<String, ShopApi> handlers;
    private final Map<String, Route> routes = new LinkedHashMap<>();

    ShopApiRouter(Map<String, ShopApi> handlers, List<Route> routes) {
        this.handlers = Map.copyOf(handlers);
        routes.forEach(route -> this.routes.put(route.operation(), route));
    }

    @Override
    public String handle(Request request) {
        String handler = Optional.ofNullable(routes.get(request.operation())).map(Route::handler).orElse(FALLBACK);
        return handlers.get(handler).handle(request);
    }

    @Override
    public List<Route> routes() {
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
