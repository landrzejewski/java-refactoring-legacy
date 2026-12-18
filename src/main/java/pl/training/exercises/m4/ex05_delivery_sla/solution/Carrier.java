package pl.training.exercises.m4.ex05_delivery_sla.solution;

/** Przewoźnik z aktualnymi warunkami usługi. */
public class Carrier {
    private final String id;
    private ServiceLevel serviceLevel;

    public Carrier(String id, ServiceLevel serviceLevel) {
        this.id = id;
        this.serviceLevel = serviceLevel;
    }

    public String id() {
        return id;
    }

    public ServiceLevel serviceLevel() {
        return serviceLevel;
    }

    public void changeServiceLevel(ServiceLevel serviceLevel) {
        this.serviceLevel = serviceLevel;
    }
}
