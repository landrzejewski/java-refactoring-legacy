package pl.training.exercises.m4.ex02_parking.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

public class Ticket {

    private static final long GRACE_MINUTES = 15;
    private static final long MINUTES_PER_DAY = 24 * 60;
    private static final long MAX_PAID_HOURS_PER_DAY = 8;

    private final String number;
    private final Vehicle vehicle;
    private final LocalDateTime entryTime;

    public Ticket(String number, Vehicle vehicle, LocalDateTime entryTime) {
        this.number = number;
        this.vehicle = vehicle;
        this.entryTime = entryTime;
    }

    public boolean isFor(String plate) {
        return vehicle.plate().equals(plate);
    }

    public String receiptAt(LocalDateTime exitTime) {
        BigDecimal fee = feeAt(exitTime);
        long minutes = minutesUntil(exitTime);
        return "Bilet: " + number + "\n"
                + "Pojazd: " + vehicle.description() + "\n"
                + "Wjazd: " + entryTime + "\n"
                + "Wyjazd: " + exitTime + "\n"
                + "Czas postoju: " + minutes / 60 + " h " + minutes % 60 + " min\n"
                + "Oplata: " + fee + "\n";
    }

    public BigDecimal feeAt(LocalDateTime exitTime) {
        if (exitTime.isBefore(entryTime)) {
            throw new IllegalArgumentException("Wyjazd przed wjazdem");
        }
        long minutes = minutesUntil(exitTime);
        if (minutes <= GRACE_MINUTES) {
            return BigDecimal.ZERO.setScale(2);
        }
        BigDecimal rate = vehicle.hourlyRate();
        BigDecimal dailyCap = rate.multiply(BigDecimal.valueOf(MAX_PAID_HOURS_PER_DAY));
        long fullDays = minutes / MINUTES_PER_DAY;
        long startedHours = (minutes % MINUTES_PER_DAY + 59) / 60;
        BigDecimal lastDay = rate.multiply(BigDecimal.valueOf(startedHours)).min(dailyCap);
        return dailyCap.multiply(BigDecimal.valueOf(fullDays)).add(lastDay).setScale(2, RoundingMode.HALF_UP);
    }

    private long minutesUntil(LocalDateTime exitTime) {
        return Duration.between(entryTime, exitTime).toMinutes();
    }
}
