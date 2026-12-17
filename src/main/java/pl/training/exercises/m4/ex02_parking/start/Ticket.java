package pl.training.exercises.m4.ex02_parking.start;

import java.time.LocalDateTime;

public class Ticket {

    private final String number;
    private final Vehicle vehicle;
    private final LocalDateTime entryTime;
    private final boolean electric;

    public Ticket(String number, Vehicle vehicle, LocalDateTime entryTime, boolean electric) {
        this.number = number;
        this.vehicle = vehicle;
        this.entryTime = entryTime;
        this.electric = electric;
    }

    public String getNumber() {
        return number;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public boolean isElectric() {
        return electric;
    }
}
