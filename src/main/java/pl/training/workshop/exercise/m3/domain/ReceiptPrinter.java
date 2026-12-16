package pl.training.workshop.exercise.m3.domain;

import java.math.BigDecimal;

public final class ReceiptPrinter {
    private Rental rental;
    private String title;
    private BigDecimal amount;

    public void selectRental(Rental rental) {
        this.rental = rental;
    }

    public void title(String title) {
        this.title = title;
    }

    public void amount(BigDecimal amount) {
        this.amount = amount;
    }

    public String print() {
        String equipment = switch (rental.getEquipment()) {
            case "EBIKE" -> "rower elektryczny";
            case "KAYAK" -> "kajak";
            default -> "rower";
        };
        return title.toUpperCase() + " " + rental.getId() + ": " + equipment
                + ", dni: " + rental.getDays() + ", kwota: " + amount.toPlainString();
    }
}
