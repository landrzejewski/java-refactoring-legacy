package pl.training.exercises.m9.ex00_coupling_map.solution;

import static pl.training.exercises.m9.ex00_coupling_map.Coupling.Kind.CODE;
import static pl.training.exercises.m9.ex00_coupling_map.Coupling.Kind.DATABASE;
import static pl.training.exercises.m9.ex00_coupling_map.Coupling.Kind.TEMPORAL;

import java.util.List;
import java.util.Map;
import java.util.Set;

import pl.training.exercises.m9.ex00_coupling_map.Coupling;
import pl.training.exercises.m9.ex00_coupling_map.CouplingDocumentation;

/**
 * Rozwiązanie: mapa sprzężeń wysyłki i powiadomień.
 *
 * <pre>
 * | moduł         | customers  | orders            | shipments  | notifications |
 * | customers     | zapis      |                   |            |               |
 * | orders        |            | odczyt, zapis     |            |               |
 * | shipping      |            | odczyt, zapis (!) | zapis      |               |
 * | notifications | odczyt (!) | odczyt (!)        | odczyt (!) | zapis         |
 * </pre>
 * (!) - dostęp do tabeli innego modułu.
 *
 * <p>Najważniejsze odkrycie: wysyłka woła powiadomienia (kod), a powiadomienia czytają tabelę przesyłek
 * wysyłki (baza). To cykl {@code shipping <-> notifications}, którego graf importów nie pokazuje.
 */
public final class CouplingMap implements CouplingDocumentation {

    @Override
    public List<Coupling> couplings() {
        return List.of(
                new Coupling("shipping", "notifications", CODE, "ShippingService woła NotificationService.shipmentSent"),
                new Coupling("shipping", "orders", DATABASE, "czyta orders.status i adres, zapisuje orders.status = \"S\""),
                new Coupling("notifications", "orders", DATABASE, "czyta orders.customer_id"),
                new Coupling("notifications", "customers", DATABASE, "czyta customers.phone i customers.email"),
                new Coupling("notifications", "shipping", DATABASE, "szuka numeru przesyłki w tabeli shipments"),
                new Coupling("shipping", "notifications", TEMPORAL,
                        "wyjątek powiadomienia po zapisaniu przesyłki przerywa nadanie, status zamówienia zostaje P"));
    }

    @Override
    public Map<String, String> tableOwners() {
        return Map.of(
                "customers", "customers",
                "orders", "orders",
                "shipments", "shipping",
                "notifications", "notifications");
    }

    @Override
    public Set<String> tableAccess() {
        return Set.of(
                "customers writes customers",
                "orders reads orders", "orders writes orders",
                "shipping reads orders", "shipping writes orders", "shipping writes shipments",
                "notifications reads customers", "notifications reads orders", "notifications reads shipments",
                "notifications writes notifications");
    }
}
