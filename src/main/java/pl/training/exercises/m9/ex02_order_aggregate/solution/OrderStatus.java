package pl.training.exercises.m9.ex02_order_aggregate.solution;

public enum OrderStatus {

    DRAFT("SZKIC"), CONFIRMED("ZATWIERDZONE");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
