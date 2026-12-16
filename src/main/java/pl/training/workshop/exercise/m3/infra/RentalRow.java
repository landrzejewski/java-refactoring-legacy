package pl.training.workshop.exercise.m3.infra;

import java.math.BigDecimal;
import java.sql.Date;

public record RentalRow(String id, String phone, String equipment, int days, Date startDate,
                        int insured, BigDecimal charged, String status) {
}
