package pl.training.exercises.m7.ex07_parcel_dispatcher;

/** Paczka do nadania: kod pocztowy odbiorcy, waga w gramach i przypisany przewoźnik. Nie zmieniaj. */
public final class Parcel {
    private final String id;
    private final String postalCode;
    private final int weightGrams;
    private String carrier;

    public Parcel(String id, String postalCode, int weightGrams) {
        this.id = id;
        this.postalCode = postalCode;
        this.weightGrams = weightGrams;
    }

    public String id() {
        return id;
    }

    public String postalCode() {
        return postalCode;
    }

    public int weightGrams() {
        return weightGrams;
    }

    /** Przewoźnik albo {@code null}, gdy paczki nie nadano. */
    public String carrier() {
        return carrier;
    }

    public void assignCarrier(String carrier) {
        this.carrier = carrier;
    }
}
