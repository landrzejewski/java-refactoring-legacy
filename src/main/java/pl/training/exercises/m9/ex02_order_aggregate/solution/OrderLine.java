package pl.training.exercises.m9.ex02_order_aggregate.solution;

/** Pozycja zamówienia. Niezmienna: zmiana ilości daje nową pozycję, którą podmienia korzeń agregatu. */
public record OrderLine(String sku, Quantity quantity, Money unitPrice) {

    public OrderLine {
        if (!unitPrice.isPositive()) {
            throw new OrderRejected("cena musi byc dodatnia");
        }
    }

    public Money value() {
        return unitPrice.times(quantity);
    }

    OrderLine increasedBy(Quantity added, Money price) {
        if (!unitPrice.equals(price)) {
            throw new OrderRejected("inna cena dla " + sku);
        }
        return new OrderLine(sku, quantity.plus(added), unitPrice);
    }

    OrderLine withQuantity(Quantity newQuantity) {
        return new OrderLine(sku, newQuantity, unitPrice);
    }
}
