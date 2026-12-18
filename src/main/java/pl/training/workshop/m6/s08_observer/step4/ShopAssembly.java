package pl.training.workshop.m6.s08_observer.step4;

import java.util.List;

import pl.training.workshop.m6.s08_observer.LoyaltyProgram;
import pl.training.workshop.m6.s08_observer.Mailer;
import pl.training.workshop.m6.s08_observer.OrderCompletion;
import pl.training.workshop.m6.s08_observer.OrderRepository;
import pl.training.workshop.m6.s08_observer.Warehouse;

/**
 * Korzeń kompozycji: miejsce, w którym aplikacja raz, przy starcie, składa obiekty. Punkt wejścia testów -
 * nie zmieniaj sygnatury konstruktora ani metody {@link #orderCompletion()}.
 *
 * <p>Tu zapada decyzja, kto słucha zdarzeń, i w jakiej kolejności.
 */
public class ShopAssembly {
    private final OrderRepository repository;
    private final Mailer mailer;
    private final Warehouse warehouse;
    private final LoyaltyProgram loyalty;

    public ShopAssembly(OrderRepository repository, Mailer mailer, Warehouse warehouse, LoyaltyProgram loyalty) {
        this.repository = repository;
        this.mailer = mailer;
        this.warehouse = warehouse;
        this.loyalty = loyalty;
    }

    public OrderCompletion orderCompletion() {
        return new OrderCompletionService(repository, List.of(
                new CustomerMailListener(mailer),
                new WarehouseReleaseListener(warehouse),
                new LoyaltyPointsListener(loyalty)));
    }
}
