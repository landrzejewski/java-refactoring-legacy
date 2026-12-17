package pl.training.exercises.m3.ex03_shop_checkout.solution.app;

/** Port: powiadomienie klienta o przyjętym zamówieniu. */
public interface CustomerNotifier {

    void orderPlaced(PlacedOrder placed);
}
