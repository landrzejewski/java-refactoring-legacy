package pl.training.exercises.m6.ex02_orders.solution;

/** Obserwator zmian statusu zamówienia. */
@FunctionalInterface
interface OrderListener {

    void onStatusChanged(StatusChange change);
}
