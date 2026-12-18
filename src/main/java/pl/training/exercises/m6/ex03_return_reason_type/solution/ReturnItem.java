package pl.training.exercises.m6.ex03_return_reason_type.solution;

/** Zwracany towar. Powód ma własny typ, więc literówka w kodzie się nie skompiluje. */
public class ReturnItem {
    private final String id;
    private ReturnReason reason;

    public ReturnItem(String id, ReturnReason reason) {
        this.id = id;
        this.reason = reason;
    }

    public String getId() {
        return id;
    }

    public ReturnReason reason() {
        return reason;
    }

    public void setReason(ReturnReason reason) {
        this.reason = reason;
    }
}
