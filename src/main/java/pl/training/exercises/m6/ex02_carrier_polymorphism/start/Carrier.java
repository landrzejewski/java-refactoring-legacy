package pl.training.exercises.m6.ex02_carrier_polymorphism.start;

import pl.training.exercises.m6.ex02_carrier_polymorphism.CarrierType;

/** Umowa z przewoźnikiem. Rodzaj zapisany polem {@code type}, reguły leżą w trzech serwisach. */
public class Carrier {
    private final String id;
    private final CarrierType type;
    private final String account;

    public Carrier(String id, CarrierType type, String account) {
        this.id = id;
        this.type = type;
        this.account = account;
    }

    public String getId() {
        return id;
    }

    public CarrierType getType() {
        return type;
    }

    /** Numer konta klienta u przewoźnika. Używa go tylko DPD, dla pozostałych jest {@code null}. */
    public String getAccount() {
        return account;
    }
}
