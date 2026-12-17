package pl.training.exercises.m3.ex01_gympass.solution;

import java.math.BigDecimal;

import pl.training.exercises.m3.ex01_gympass.PassDesk;
import pl.training.exercises.m3.ex01_gympass.PassType;
import pl.training.exercises.m3.ex01_gympass.Quote;

public class GymDesk implements PassDesk {

    private static final BigDecimal NO_FEE = new BigDecimal("0.00");

    // Wpisowe: promocja działu marketingu.
    private static final BigDecimal JOINING_FEE = new BigDecimal("49.00");
    private static final int JOINING_FEE_WAIVED_FROM_MONTHS = 12;

    // Opłata za przerwę: regulamin klubu.
    private static final BigDecimal LATE_RENEWAL_FEE = new BigDecimal("49.00");
    private static final int RENEWAL_GRACE_DAYS = 30;

    @Override
    public Quote sell(PassType type, int months, boolean student) {
        return new Quote(PassPrice.of(type, months, student), joiningFee(months));
    }

    @Override
    public Quote renew(PassType type, int months, boolean student, int daysAfterExpiry) {
        return new Quote(PassPrice.of(type, months, student), lateRenewalFee(daysAfterExpiry));
    }

    private static BigDecimal joiningFee(int months) {
        return months >= JOINING_FEE_WAIVED_FROM_MONTHS ? NO_FEE : JOINING_FEE;
    }

    private static BigDecimal lateRenewalFee(int daysAfterExpiry) {
        return daysAfterExpiry > RENEWAL_GRACE_DAYS ? LATE_RENEWAL_FEE : NO_FEE;
    }
}
