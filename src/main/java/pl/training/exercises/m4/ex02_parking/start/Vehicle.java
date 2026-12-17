package pl.training.exercises.m4.ex02_parking.start;

public class Vehicle {

    private final String plate;
    private final String type;

    public Vehicle(String plate, String type) {
        this.plate = plate;
        this.type = type;
    }

    public String getPlate() {
        return plate;
    }

    public String getType() {
        return type;
    }
}
