package pl.training.exercises.m4.ex03_restaurant.start;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m4.ex03_restaurant.Reservation;

public class Table {

    public int number;
    public int seats;
    public boolean outdoor;
    public List<Reservation> reservations = new ArrayList<>();

    public List<Reservation> getReservations() {
        return reservations;
    }
}
