package pl.training.exercises.m4.ex02_parking.solution;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.exercises.m4.ex02_parking.ParkingDesk;

public class ParkingLot implements ParkingDesk {

    private final String name;
    private final Address address;
    private final Operator operator;
    private final int capacity;
    private final Map<String, Ticket> tickets = new LinkedHashMap<>();
    private int issued;

    public ParkingLot(String name, String street, String postalCode, String city,
                      String operatorName, String operatorTaxId, String operatorPhone, int capacity) {
        this(name, new Address(street, postalCode, city), new Operator(operatorName, operatorTaxId, operatorPhone), capacity);
    }

    public ParkingLot(String name, Address address, Operator operator, int capacity) {
        this.name = name;
        this.address = address;
        this.operator = operator;
        this.capacity = capacity;
    }

    @Override
    public String enter(String plate, String vehicleType, boolean electric, LocalDateTime at) {
        if (tickets.size() >= capacity) {
            throw new IllegalStateException("Brak wolnych miejsc");
        }
        if (tickets.values().stream().anyMatch(ticket -> ticket.isFor(plate))) {
            throw new IllegalStateException("Pojazd " + plate + " jest juz na parkingu");
        }
        issued++;
        String number = String.format("P%04d", issued);
        tickets.put(number, new Ticket(number, new Vehicle(plate, vehicleType, electric), at));
        return number;
    }

    @Override
    public String exit(String ticketNumber, LocalDateTime at) {
        Ticket ticket = tickets.get(ticketNumber);
        if (ticket == null) {
            throw new IllegalArgumentException("Nieznany bilet " + ticketNumber);
        }
        String receipt = ticket.receiptAt(at);
        tickets.remove(ticketNumber);
        return name + "\n"
                + address.line() + "\n"
                + "Operator: " + operator.nameWithTaxId() + "\n"
                + receipt;
    }

    @Override
    public String sign() {
        return name + "\n"
                + address.line() + "\n"
                + "Wolne miejsca: " + (capacity - tickets.size()) + " z " + capacity + "\n"
                + "Kontakt: " + operator.nameWithPhone() + "\n";
    }
}
