package pl.training.exercises.m4.ex02_parking.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.exercises.m4.ex02_parking.ParkingDesk;

public class ParkingLot implements ParkingDesk {

    private static final long GRACE_MINUTES = 15;
    private static final long MINUTES_PER_DAY = 24 * 60;
    private static final long MAX_PAID_HOURS_PER_DAY = 8;
    private static final BigDecimal CAR_RATE = new BigDecimal("5.00");
    private static final BigDecimal MOTORCYCLE_RATE = new BigDecimal("2.50");
    private static final BigDecimal VAN_RATE = new BigDecimal("8.00");
    private static final BigDecimal ELECTRIC_FACTOR = new BigDecimal("0.5");

    private final String name;
    private final String street;
    private final String postalCode;
    private final String city;
    private final String operatorName;
    private final String operatorTaxId;
    private final String operatorPhone;
    private final int capacity;
    private final Map<String, Ticket> tickets = new LinkedHashMap<>();
    private int issued;

    public ParkingLot(String name, String street, String postalCode, String city,
                      String operatorName, String operatorTaxId, String operatorPhone, int capacity) {
        this.name = name;
        this.street = street;
        this.postalCode = postalCode;
        this.city = city;
        this.operatorName = operatorName;
        this.operatorTaxId = operatorTaxId;
        this.operatorPhone = operatorPhone;
        this.capacity = capacity;
    }

    @Override
    public String enter(String plate, String vehicleType, boolean electric, LocalDateTime at) {
        if (tickets.size() >= capacity) {
            throw new IllegalStateException("Brak wolnych miejsc");
        }
        for (Ticket ticket : tickets.values()) {
            if (ticket.getVehicle().getPlate().equals(plate)) {
                throw new IllegalStateException("Pojazd " + plate + " jest juz na parkingu");
            }
        }
        issued++;
        String number = String.format("P%04d", issued);
        tickets.put(number, new Ticket(number, new Vehicle(plate, vehicleType), at, electric));
        return number;
    }

    @Override
    public String exit(String ticketNumber, LocalDateTime at) {
        Ticket ticket = tickets.get(ticketNumber);
        if (ticket == null) {
            throw new IllegalArgumentException("Nieznany bilet " + ticketNumber);
        }
        BigDecimal fee = calculateFee(ticket, at);
        tickets.remove(ticketNumber);
        long minutes = Duration.between(ticket.getEntryTime(), at).toMinutes();
        return name + "\n"
                + street + ", " + postalCode + " " + city + "\n"
                + "Operator: " + operatorName + ", NIP " + operatorTaxId + "\n"
                + "Bilet: " + ticket.getNumber() + "\n"
                + "Pojazd: " + describeVehicle(ticket) + "\n"
                + "Wjazd: " + ticket.getEntryTime() + "\n"
                + "Wyjazd: " + at + "\n"
                + "Czas postoju: " + minutes / 60 + " h " + minutes % 60 + " min\n"
                + "Oplata: " + fee + "\n";
    }

    @Override
    public String sign() {
        return name + "\n"
                + street + ", " + postalCode + " " + city + "\n"
                + "Wolne miejsca: " + (capacity - tickets.size()) + " z " + capacity + "\n"
                + "Kontakt: " + operatorName + ", tel. " + operatorPhone + "\n";
    }

    BigDecimal calculateFee(Ticket ticket, LocalDateTime exitTime) {
        if (exitTime.isBefore(ticket.getEntryTime())) {
            throw new IllegalArgumentException("Wyjazd przed wjazdem");
        }
        long minutes = Duration.between(ticket.getEntryTime(), exitTime).toMinutes();
        if (minutes <= GRACE_MINUTES) {
            return BigDecimal.ZERO.setScale(2);
        }
        BigDecimal rate = hourlyRate(ticket.getVehicle(), ticket.isElectric());
        BigDecimal dailyCap = rate.multiply(BigDecimal.valueOf(MAX_PAID_HOURS_PER_DAY));
        long fullDays = minutes / MINUTES_PER_DAY;
        long startedHours = (minutes % MINUTES_PER_DAY + 59) / 60;
        BigDecimal lastDay = rate.multiply(BigDecimal.valueOf(startedHours)).min(dailyCap);
        return dailyCap.multiply(BigDecimal.valueOf(fullDays)).add(lastDay).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal hourlyRate(Vehicle vehicle, boolean electric) {
        BigDecimal rate = switch (vehicle.getType()) {
            case "MOTORCYCLE" -> MOTORCYCLE_RATE;
            case "VAN" -> VAN_RATE;
            default -> CAR_RATE;
        };
        return electric ? rate.multiply(ELECTRIC_FACTOR) : rate;
    }

    private String describeVehicle(Ticket ticket) {
        return ticket.getVehicle().getPlate() + " (" + ticket.getVehicle().getType()
                + (ticket.isElectric() ? ", elektryczny" : "") + ")";
    }
}
