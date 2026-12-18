package pl.training.workshop.m8.s01_branchbyabstraction.step2;

import java.math.BigDecimal;

import pl.training.workshop.m8.s01_branchbyabstraction.BookingRequest;
import pl.training.workshop.m8.s01_branchbyabstraction.Screening;
import pl.training.workshop.shared.Money;

/**
 * Krok 2: stary cennik za abstrakcją {@link TicketPricing}.
 * <p>
 * Wnętrze bez zmian. Zmieniła się tylko sygnatura i ostatnia linia: wynik double zamieniamy na
 * Money na samej granicy klasy. To mały adapter, który pozwala staremu kodowi spełnić kontrakt
 * zaprojektowany pod nową implementację, zamiast ciągnąć double do abstrakcji.
 */
public final class LegacyTicketPricing implements TicketPricing {
    @Override
    public Money total(BookingRequest request) {
        Screening s = request.screening();
        double sum = 0; // kwoty w double - zaokrąglenie dopiero na samym końcu
        for (int i = 0; i < request.seats().size(); i++) {
            double p = 0;
            int f = s.format(); // 1 = 2D, 2 = 3D, 3 = IMAX; nieznany kod daje cenę 0
            if (f == 1) {
                p = 25.00;
            } else if (f == 2) {
                p = 32.00;
            } else if (f == 3) {
                p = 40.00;
            }
            String type = request.types().get(i);
            if (type.equals("S")) {
                p = p - p * 0.25;
            } else if (type.equals("E")) {
                p = p - p * 0.30;
            } else if (type.equals("C")) {
                p = p - p * 0.40;
            }
            if (s.start().getHour() < 12) {
                p = p - 5;
            }
            if (Integer.parseInt(request.seats().get(i).substring(1)) >= s.vipFromRow()) {
                p = p + 10;
            }
            if (f == 2 && !request.ownGlasses()) {
                p = p + 3;
            }
            sum = sum + p;
        }
        if (request.seats().size() >= 10) {
            sum = sum - sum * 0.10;
        }
        sum = Math.round(sum * 100) / 100.0; // jedno zaokrąglenie dla całej sumy
        double total = sum;
        if (request.web()) {
            total = total + 2.00 * request.seats().size();
        }
        return new Money(BigDecimal.valueOf(total)); // adapter double -> Money na granicy klasy
    }
}
