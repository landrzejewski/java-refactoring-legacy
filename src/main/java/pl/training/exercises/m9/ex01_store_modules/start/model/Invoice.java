package pl.training.exercises.m9.ex01_store_modules.start.model;

public class Invoice {

    private final String number;
    private final String orderId;
    private final String content;

    public Invoice(String number, String orderId, String content) {
        this.number = number;
        this.orderId = orderId;
        this.content = content;
    }

    public String getNumber() {
        return number;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getContent() {
        return content;
    }
}
