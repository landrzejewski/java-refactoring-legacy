package pl.training.exercises.m3.ex03_shop_checkout.solution.adapter;

import pl.training.exercises.m3.ex03_shop_checkout.Database;
import pl.training.exercises.m3.ex03_shop_checkout.solution.app.OrderStore;
import pl.training.exercises.m3.ex03_shop_checkout.solution.domain.Order;

/** Adapter wyjściowy: jedyne miejsce, które zna kolumny tabeli orders i format numeru. */
public final class DatabaseOrderStore implements OrderStore {

    private final Database database;

    public DatabaseOrderStore(Database database) {
        this.database = database;
    }

    @Override
    public String save(String email, Order order) {
        String number = "ZAM-" + database.nextId("orders");
        database.insert("orders", number, email, order.itemCount(), order.total());
        return number;
    }
}
